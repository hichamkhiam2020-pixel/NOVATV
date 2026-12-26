package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.HiTvContainer
import com.example.data.local.HiTvPrefs
import com.example.data.model.AppLanguage
import com.example.data.model.ChannelItem
import com.example.data.model.CountrySummary
import com.example.data.model.MovieItem
import com.example.data.model.RecentlyWatchedItem
import com.example.data.model.StreamStatus
import com.example.data.model.SyncState
import com.example.data.network.IptvOrgSource
import com.example.data.network.PlaylistSourceStatus
import com.example.data.network.SnrtResolutionResult
import com.example.data.repository.HiTvRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChannelFilter(
    val country: String? = null,
    val category: String? = null,
    val favoritesOnly: Boolean = false,
    val hideBroken: Boolean = true,
    val query: String = "",
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class HiTvViewModel(
    private val container: HiTvContainer,
) : ViewModel() {

    private val repository: HiTvRepository = container.repository
    private val preferences = container.preferences

    val isOnline: StateFlow<Boolean> = container.networkMonitor.isOnline
    val isUnmeteredFast: StateFlow<Boolean> = container.networkMonitor.isUnmeteredFast
    val snrtBuildDefaultBaseUrl: String get() = container.snrtClient.buildDefaultBaseUrl
    val isSnrtApiConfigured: Boolean get() = container.snrtClient.isConfigured

    val prefs: StateFlow<HiTvPrefs> = preferences.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HiTvPrefs())

    val syncState: StateFlow<SyncState> = repository.syncState
    val sourceStatuses: StateFlow<Map<IptvOrgSource, PlaylistSourceStatus>> = repository.sourceStatuses

    val moroccoChannels: StateFlow<List<ChannelItem>> = repository.moroccoChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val popularChannels: StateFlow<List<ChannelItem>> = repository.popularChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val sportsChannels: StateFlow<List<ChannelItem>> = repository.sportsChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val documentaryChannels: StateFlow<List<ChannelItem>> = repository.documentaryChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val newsChannels: StateFlow<List<ChannelItem>> = repository.newsChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val playableChannels: StateFlow<List<ChannelItem>> = repository.playableChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recentlyWatched: StateFlow<List<RecentlyWatchedItem>> = repository.recentlyWatched
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val movies: StateFlow<List<MovieItem>> = repository.movies
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val countries: StateFlow<List<CountrySummary>> = repository.countries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val categoryCounts: StateFlow<Map<String, Int>> = repository.categoryCounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val totalEnabledCount: StateFlow<Int> = repository.totalEnabledCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val brokenCount: StateFlow<Int> = repository.brokenCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val favoriteCount: StateFlow<Int> = repository.favoriteCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val _orderedChannelIds = MutableStateFlow<List<String>>(emptyList())
    val orderedChannelIds: StateFlow<List<String>> = _orderedChannelIds.asStateFlow()

    private val _filter = MutableStateFlow(ChannelFilter())
    val filter: StateFlow<ChannelFilter> = _filter.asStateFlow()

    val pagedChannels: Flow<PagingData<ChannelItem>> = _filter
        .debounce { f -> if (f.query.isBlank()) 0L else 180L }
        .distinctUntilChanged()
        .flatMapLatest { f ->
            repository.pagedChannels(
                country = f.country,
                category = f.category,
                favoritesOnly = f.favoritesOnly,
                hideBroken = f.hideBroken,
                rawQuery = f.query,
            )
        }
        .cachedIn(viewModelScope)

    /** Unfiltered stream (including UNAVAILABLE rows) exclusively for Channel Manager. */
    val pagedManagerChannels: Flow<PagingData<ChannelItem>> = repository.pagedChannels(
        country = null,
        category = null,
        favoritesOnly = false,
        hideBroken = false,
        rawQuery = "",
    ).cachedIn(viewModelScope)

    private val _favoritesFilterQuery = MutableStateFlow("")
    val favoritesFilterQuery: StateFlow<String> = _favoritesFilterQuery.asStateFlow()

    val pagedFavorites: Flow<PagingData<ChannelItem>> = _favoritesFilterQuery
        .debounce { q -> if (q.isBlank()) 0L else 180L }
        .distinctUntilChanged()
        .flatMapLatest { q ->
            repository.pagedChannels(
                country = null,
                category = null,
                favoritesOnly = true,
                hideBroken = false,
                rawQuery = q,
            )
        }
        .cachedIn(viewModelScope)

    init {
        viewModelScope.launch {
            repository.bootstrapAndRefresh()
            _orderedChannelIds.value = repository.getOrderedChannelIds()
        }
    }

    fun observeChannel(channelId: String): Flow<ChannelItem?> = repository.observeChannel(channelId)

    fun observeMovie(movieId: String): Flow<MovieItem?> = repository.observeMovie(movieId)

    suspend fun resolveAuthorizedSnrt(channelId: String): SnrtResolutionResult =
        repository.resolveAuthorizedSnrtPlayback(channelId)

    fun saveSnrtBackendConfig(enabled: Boolean, backendProxyUrl: String) {
        viewModelScope.launch {
            repository.saveSnrtBackendConfig(enabled, backendProxyUrl)
        }
    }

    fun testSnrtBackendProxy(
        url: String,
        onResult: (com.example.data.network.BackendCheckResult) -> Unit,
    ) {
        viewModelScope.launch {
            onResult(repository.testSnrtBackendProxy(url))
        }
    }

    fun markChannelStatus(channelId: String, status: StreamStatus) {
        viewModelScope.launch {
            repository.markChannelStatus(channelId, status)
        }
    }

    fun verifyChannelHealth(channel: ChannelItem, onResult: ((StreamStatus) -> Unit)? = null) {
        viewModelScope.launch {
            val status = repository.verifyChannelStatus(channel)
            onResult?.invoke(status)
        }
    }

    fun recordChannelWatched(channel: ChannelItem) {
        viewModelScope.launch {
            repository.recordRecentlyWatched(
                RecentlyWatchedItem(
                    id = channel.id,
                    name = channel.name,
                    logo = channel.logo,
                    category = channel.category,
                    streamType = channel.streamType,
                    url = channel.url,
                    isMovie = false,
                    watchedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    fun recordMovieWatched(movie: MovieItem) {
        viewModelScope.launch {
            repository.recordRecentlyWatched(
                RecentlyWatchedItem(
                    id = movie.id,
                    name = movie.title,
                    logo = movie.posterUrl,
                    category = movie.genre,
                    streamType = movie.streamType,
                    url = movie.streamUrl,
                    isMovie = true,
                    watchedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    fun setChannelFilter(
        country: String? = null,
        category: String? = null,
        favoritesOnly: Boolean = false,
        hideBroken: Boolean = true,
        query: String = "",
    ) {
        _filter.value = ChannelFilter(
            country = country,
            category = category,
            favoritesOnly = favoritesOnly,
            hideBroken = hideBroken,
            query = query,
        )
        // Lazy country loading: fetch IPTV-org playlist in background ONLY when user opens that country
        if (country != null) {
            viewModelScope.launch {
                repository.ensureCountrySyncedIfStale(country)
                _orderedChannelIds.value = repository.getOrderedChannelIds()
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _filter.update { it.copy(query = query) }
    }

    fun updateFavoritesSearchQuery(query: String) {
        _favoritesFilterQuery.value = query
    }

    fun toggleFavoritesFilter() {
        _filter.update { it.copy(favoritesOnly = !it.favoritesOnly) }
    }

    fun toggleHideBroken() {
        _filter.update { it.copy(hideBroken = !it.hideBroken) }
    }

    fun clearCountryAndCategoryFilter() {
        _filter.update { it.copy(country = null, category = null) }
    }

    fun toggleFavorite(channelId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(channelId)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferences.setLanguage(language)
        }
    }

    fun toggleLanguage() {
        val next = if (prefs.value.language == AppLanguage.ARABIC) AppLanguage.FRENCH else AppLanguage.ARABIC
        setLanguage(next)
    }

    fun saveAndRefreshRemoteUrl(url: String) {
        viewModelScope.launch {
            val clean = url.trim()
            preferences.setRemoteJsonUrl(clean)
            if (clean.isBlank()) {
                repository.seedFromBundledSample()
            } else {
                repository.refreshFromRemote(clean)
            }
            _orderedChannelIds.value = repository.getOrderedChannelIds()
        }
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            repository.refreshFromRemote()
            _orderedChannelIds.value = repository.getOrderedChannelIds()
        }
    }

    fun resetToSample() {
        viewModelScope.launch {
            preferences.setRemoteJsonUrl("")
            repository.seedFromBundledSample()
            _orderedChannelIds.value = repository.getOrderedChannelIds()
        }
    }

    private val _isValidatingStreams = MutableStateFlow(false)
    val isValidatingStreams: StateFlow<Boolean> = _isValidatingStreams.asStateFlow()

    private val _validationSummary = MutableStateFlow<String?>(null)
    val validationSummary: StateFlow<String?> = _validationSummary.asStateFlow()

    fun syncIptvOrgSource(source: IptvOrgSource, force: Boolean = true) {
        viewModelScope.launch {
            repository.syncIptvOrgSource(source, force = force)
            _orderedChannelIds.value = repository.getOrderedChannelIds()
        }
    }

    fun syncAllPriorityCountries() {
        viewModelScope.launch {
            for (src in IptvOrgSource.priorityCountries) {
                repository.syncIptvOrgSource(src, force = true)
            }
            _orderedChannelIds.value = repository.getOrderedChannelIds()
        }
    }

    fun saveCustomChannel(
        id: String?,
        name: String,
        country: String,
        category: String,
        logo: String,
        streamType: String,
        url: String,
    ) {
        viewModelScope.launch {
            repository.saveCustomChannel(id, name, country, category, logo, streamType, url)
            _orderedChannelIds.value = repository.getOrderedChannelIds()
        }
    }

    fun deleteChannel(channelId: String) {
        viewModelScope.launch {
            repository.deleteChannel(channelId)
            _orderedChannelIds.value = repository.getOrderedChannelIds()
        }
    }

    fun deleteBrokenChannels() {
        viewModelScope.launch {
            val removed = repository.deleteBrokenChannels()
            _validationSummary.value = if (prefs.value.language == AppLanguage.ARABIC) {
                "تم حذف $removed قناة معطلة"
            } else {
                "$removed chaînes indisponibles supprimées"
            }
            _orderedChannelIds.value = repository.getOrderedChannelIds()
        }
    }

    fun importM3uFromUrl(url: String, onComplete: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            val res = repository.importM3uFromUrl(url)
            _orderedChannelIds.value = repository.getOrderedChannelIds()
            onComplete(res)
        }
    }

    fun importM3uFromUri(uri: android.net.Uri, onComplete: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            val res = repository.importM3uFromUri(uri)
            _orderedChannelIds.value = repository.getOrderedChannelIds()
            onComplete(res)
        }
    }

    fun validateAllConfiguredStreams(country: String? = null) {
        if (_isValidatingStreams.value) return
        viewModelScope.launch {
            _isValidatingStreams.value = true
            _validationSummary.value = null
            val (live, broken, total) = repository.validateConfiguredStreams(country = country, maxCount = 60)
            _validationSummary.value = if (total == 0) {
                if (prefs.value.language == AppLanguage.ARABIC) "لا توجد قنوات بروابط مضافة للفحص" else "Aucune chaîne configurée à vérifier"
            } else {
                if (prefs.value.language == AppLanguage.ARABIC) {
                    "تم فحص $total: $live متاحة • $broken معطلة (مخفية من القوائم)"
                } else {
                    "$total vérifiées : $live actives • $broken indisponibles (masquées)"
                }
            }
            _isValidatingStreams.value = false
        }
    }

    fun retestBrokenStreams() {
        if (_isValidatingStreams.value) return
        viewModelScope.launch {
            _isValidatingStreams.value = true
            _validationSummary.value = null
            val (live, broken, total) = repository.retestUnavailableStreams(maxCount = 40)
            _validationSummary.value = if (total == 0) {
                if (prefs.value.language == AppLanguage.ARABIC) "لا توجد قنوات معطلة لإعادة الفحص" else "Aucune chaîne indisponible à revérifier"
            } else {
                if (prefs.value.language == AppLanguage.ARABIC) {
                    "إعادة فحص $total: $live عادت للعمل • $broken لا تزال معطلة"
                } else {
                    "$total revérifiées : $live rétablies • $broken encore indisponibles"
                }
            }
            _isValidatingStreams.value = false
        }
    }

    fun clearSyncBanner() {
        repository.clearSyncMessage()
    }

    class Factory(private val container: HiTvContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HiTvViewModel(container) as T
        }
    }
}
