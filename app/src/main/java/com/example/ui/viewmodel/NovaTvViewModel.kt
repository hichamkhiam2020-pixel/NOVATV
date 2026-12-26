package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.NovaAppContainer
import com.example.data.local.AppLanguage
import com.example.data.local.NovaPreferences
import com.example.data.model.CatalogState
import com.example.data.model.CatalogStats
import com.example.data.model.ChannelCategory
import com.example.data.model.StreamAvailability
import com.example.data.model.TvChannel
import com.example.data.network.LiveValidationResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class NovaTvViewModel(
    container: NovaAppContainer,
) : ViewModel() {

    private val repo = container.channelRepository
    private val prefsRepo = container.preferencesRepository

    val prefs: StateFlow<NovaPreferences> = prefsRepo.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NovaPreferences(),
    )

    val favorites: StateFlow<List<TvChannel>> = repo.favorites.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val cachedCount: StateFlow<Int> = repo.cachedCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = 0,
    )

    private val _catalogState = MutableStateFlow<CatalogState>(CatalogState.Loading)
    val catalogState: StateFlow<CatalogState> = _catalogState.asStateFlow()

    private val _catalogStats = MutableStateFlow(CatalogStats())
    val catalogStats: StateFlow<CatalogStats> = _catalogStats.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _activeChannel = MutableStateFlow<TvChannel?>(null)
    val activeChannel: StateFlow<TvChannel?> = _activeChannel.asStateFlow()

    private val _checkingIds = MutableStateFlow<Set<String>>(emptySet())
    val checkingIds: StateFlow<Set<String>> = _checkingIds.asStateFlow()

    private val _lastMonitorCheckMillis = MutableStateFlow(0L)
    val lastMonitorCheckMillis: StateFlow<Long> = _lastMonitorCheckMillis.asStateFlow()

    private var lastDiscoveredCount: Int = 0

    init {
        loadCatalog(forceRefresh = false)
        startAutomaticLiveMonitoring()
    }

    fun loadCatalog(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            if (forceRefresh) {
                _isRefreshing.value = true
            } else {
                _catalogState.value = CatalogState.Loading
            }
            val result = repo.loadCatalog(forceRefresh = forceRefresh)
            _catalogState.value = result
            if (result is CatalogState.Success) {
                lastDiscoveredCount = result.stats.totalDiscovered.coerceAtLeast(result.channels.size)
                _catalogStats.value = result.stats

                // Initial lightweight live validation prioritizing Morocco, Arabic Sports, and beIN FTA
                val priority = result.channels
                    .filter {
                        it.hasPlayableUrl &&
                            it.availability == StreamAvailability.PLAYABLE_UNVERIFIED &&
                            (it.isMorocco || it.isBeinMena || (it.isArabic && it.category == ChannelCategory.SPORTS))
                    }
                    .take(10)
                if (priority.isNotEmpty()) {
                    checkBatchAvailability(priority, maxCount = 10)
                }
            }
            _isRefreshing.value = false
        }
    }

    private fun startAutomaticLiveMonitoring() {
        viewModelScope.launch {
            delay(45_000L)
            while (isActive) {
                val cur = _catalogState.value
                if (cur is CatalogState.Success && _checkingIds.value.isEmpty()) {
                    val now = System.currentTimeMillis()
                    val stalePriority = cur.channels
                        .filter { ch ->
                            ch.hasPlayableUrl &&
                                (ch.isMorocco || ch.isBeinMena || (ch.isArabic && ch.category == ChannelCategory.SPORTS)) &&
                                (now - ch.lastCheckedMillis) > MONITOR_STALE_MS
                        }
                        .sortedBy { it.lastCheckedMillis }
                        .take(MONITOR_BATCH_SIZE)

                    if (stalePriority.isNotEmpty()) {
                        checkBatchAvailability(stalePriority, maxCount = MONITOR_BATCH_SIZE)
                    }
                }
                delay(MONITOR_INTERVAL_MS)
            }
        }
    }

    fun openChannel(channel: TvChannel) {
        _activeChannel.value = channel
        if (channel.hasPlayableUrl && channel.availability == StreamAvailability.PLAYABLE_UNVERIFIED) {
            checkAvailability(channel)
        }
    }

    fun checkAvailability(channel: TvChannel) {
        if (!channel.hasPlayableUrl || channel.id in _checkingIds.value) return
        viewModelScope.launch {
            _checkingIds.value = _checkingIds.value + channel.id
            val result = repo.validateChannelLiveStatus(channel)
            applyValidationResult(channel.id, result)
            _lastMonitorCheckMillis.value = result.checkedAtMillis
            _checkingIds.value = _checkingIds.value - channel.id
        }
    }

    fun checkBatchAvailability(channels: List<TvChannel>, maxCount: Int = 12) {
        viewModelScope.launch {
            val targets = channels
                .filter { it.hasPlayableUrl && it.id !in _checkingIds.value }
                .take(maxCount)
            for (ch in targets) {
                _checkingIds.value = _checkingIds.value + ch.id
                val result = repo.validateChannelLiveStatus(ch)
                applyValidationResult(ch.id, result)
                _lastMonitorCheckMillis.value = result.checkedAtMillis
                _checkingIds.value = _checkingIds.value - ch.id
                delay(150L)
            }
        }
    }

    private fun applyValidationResult(channelId: String, result: LiveValidationResult) {
        val active = _activeChannel.value
        if (active?.id == channelId) {
            _activeChannel.value = active.copy(
                availability = result.availability,
                streamQuality = result.streamQuality ?: active.streamQuality,
                isVodOrDelayed = result.isVodOrDelayed,
                liveProgramDateTimeMillis = result.liveProgramDateTimeMillis,
                statusDetail = result.statusDetail,
                lastCheckedMillis = result.checkedAtMillis,
            )
        }

        val current = _catalogState.value
        if (current is CatalogState.Success) {
            val updated = current.channels.map { ch ->
                if (ch.id == channelId) {
                    ch.copy(
                        availability = result.availability,
                        streamQuality = result.streamQuality ?: ch.streamQuality,
                        isVodOrDelayed = result.isVodOrDelayed,
                        liveProgramDateTimeMillis = result.liveProgramDateTimeMillis,
                        statusDetail = result.statusDetail,
                        lastCheckedMillis = result.checkedAtMillis,
                    )
                } else {
                    ch
                }
            }
            val newStats = repo.computeStats(
                channels = updated,
                discoveredCount = lastDiscoveredCount.coerceAtLeast(updated.size),
                lastSyncMillis = current.lastUpdatedMillis,
                lastMonitoredMillis = result.checkedAtMillis,
            )
            _catalogStats.value = newStats
            _catalogState.value = current.copy(
                channels = updated,
                lastMonitoredMillis = result.checkedAtMillis,
                stats = newStats,
            )
        }
    }

    fun toggleFavorite(channel: TvChannel) {
        viewModelScope.launch {
            repo.toggleFavorite(channel)
        }
    }

    fun removeFavorite(channelId: String) {
        viewModelScope.launch {
            repo.removeFavorite(channelId)
        }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
        }
    }

    fun setShowHttpsOnly(httpsOnly: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowHttpsOnly(httpsOnly)
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            repo.clearCache()
            loadCatalog(forceRefresh = true)
        }
    }

    companion object {
        private const val MONITOR_INTERVAL_MS = 3L * 60L * 1000L
        private const val MONITOR_STALE_MS = 3L * 60L * 1000L
        private const val MONITOR_BATCH_SIZE = 6
    }

    class Factory(private val container: NovaAppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NovaTvViewModel(container) as T
        }
    }
}
