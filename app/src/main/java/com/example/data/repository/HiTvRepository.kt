package com.example.data.repository

import android.content.Context
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.data.local.ChannelEntity
import com.example.data.local.HiTvChannelDao
import com.example.data.local.HiTvFavoriteDao
import com.example.data.local.HiTvPreferences
import com.example.data.local.MovieDao
import com.example.data.local.MovieSeedCatalog
import com.example.data.local.RecentlyWatchedDao
import com.example.data.local.RecentlyWatchedEntity
import com.example.data.model.ChannelItem
import com.example.data.model.CountrySummary
import com.example.data.model.HiTvCategory
import com.example.data.model.MovieItem
import com.example.data.model.RecentlyWatchedItem
import com.example.data.model.StreamStatus
import com.example.data.model.SyncState
import com.example.data.network.ChannelJsonParser
import com.example.data.network.IptvOrgSource
import com.example.data.network.M3uPlaylistParser
import com.example.data.network.PlaylistSourceStatus
import com.example.data.network.SnrtIntegrationClient
import com.example.data.network.SnrtResolutionResult
import com.example.data.network.StreamHealthChecker
import com.example.data.network.TextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class HiTvRepository(
    private val context: Context,
    private val channelDao: HiTvChannelDao,
    private val favoriteDao: HiTvFavoriteDao,
    private val recentlyWatchedDao: RecentlyWatchedDao,
    private val movieDao: MovieDao,
    private val preferences: HiTvPreferences,
    val snrtClient: SnrtIntegrationClient,
    private val healthChecker: StreamHealthChecker,
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val syncLocks = IptvOrgSource.entries.associateWith { Mutex() }

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    private val _sourceStatuses = MutableStateFlow<Map<IptvOrgSource, PlaylistSourceStatus>>(
        IptvOrgSource.entries.associateWith { PlaylistSourceStatus(source = it) }
    )
    val sourceStatuses: StateFlow<Map<IptvOrgSource, PlaylistSourceStatus>> = _sourceStatuses.asStateFlow()

    val moroccoChannels: Flow<List<ChannelItem>> = channelDao.observeMoroccoChannels()
        .map { rows -> rows.map { it.toModel() } }

    val popularChannels: Flow<List<ChannelItem>> = channelDao.observePopularChannels()
        .map { rows -> rows.map { it.toModel() } }

    val sportsChannels: Flow<List<ChannelItem>> = channelDao.observeByCategory(HiTvCategory.SPORTS.key)
        .map { rows -> rows.map { it.toModel() } }

    val documentaryChannels: Flow<List<ChannelItem>> = channelDao.observeByCategory(HiTvCategory.DOCUMENTARY.key)
        .map { rows -> rows.map { it.toModel() } }

    val newsChannels: Flow<List<ChannelItem>> = channelDao.observeByCategory(HiTvCategory.NEWS.key)
        .map { rows -> rows.map { it.toModel() } }

    val playableChannels: Flow<List<ChannelItem>> = channelDao.observePlayableChannels()
        .map { rows -> rows.map { it.toModel() } }

    val recentlyWatched: Flow<List<RecentlyWatchedItem>> = recentlyWatchedDao.observeRecent()
        .map { rows -> rows.map { it.toModel() } }

    val movies: Flow<List<MovieItem>> = movieDao.observeAll()
        .map { rows -> rows.map { it.toModel() } }

    val countries: Flow<List<CountrySummary>> = channelDao.observeCountries()

    val categoryCounts: Flow<Map<String, Int>> = channelDao.observeCategoryCounts()
        .map { list -> list.associate { it.category to it.channelCount } }

    val totalEnabledCount: Flow<Int> = channelDao.observeEnabledCount()

    val brokenCount: Flow<Int> = channelDao.observeBrokenCount()

    val favoriteCount: Flow<Int> = favoriteDao.observeFavoriteCount()

    fun observeChannel(id: String): Flow<ChannelItem?> = channelDao.observeChannelById(id)
        .map { it?.toModel() }

    fun observeMovie(id: String): Flow<MovieItem?> = movieDao.observeById(id)
        .map { it?.toModel() }

    fun pagedChannels(
        country: String?,
        category: String?,
        favoritesOnly: Boolean,
        hideBroken: Boolean,
        rawQuery: String,
    ): Flow<PagingData<ChannelItem>> {
        val normalizedQuery = TextNormalizer.normalize(rawQuery).ifBlank { null }
        val normalizedCountry = country?.trim()?.ifBlank { null }
        val normalizedCategory = category?.trim()?.ifBlank { null }

        return Pager(
            config = PagingConfig(
                pageSize = 40,
                prefetchDistance = 20,
                initialLoadSize = 60,
                enablePlaceholders = false,
            ),
            pagingSourceFactory = {
                channelDao.pagingChannels(
                    country = normalizedCountry,
                    category = normalizedCategory,
                    favoritesOnly = favoritesOnly,
                    hideBroken = hideBroken,
                    query = normalizedQuery,
                )
            },
        ).flow.map { pagingData -> pagingData.map { it.toModel() } }
    }

    suspend fun getOrderedChannelIds(): List<String> = withContext(Dispatchers.IO) {
        channelDao.getOrderedChannelIds()
    }

    suspend fun toggleFavorite(channelId: String) = withContext(Dispatchers.IO) {
        favoriteDao.toggleFavorite(channelId)
    }

    suspend fun recordRecentlyWatched(item: RecentlyWatchedItem) = withContext(Dispatchers.IO) {
        recentlyWatchedDao.record(
            RecentlyWatchedEntity(
                id = item.id,
                name = item.name,
                logo = item.logo,
                category = item.category,
                streamType = item.streamType,
                url = item.url,
                isMovie = item.isMovie,
                watchedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun resolveAuthorizedSnrtPlayback(channelId: String): SnrtResolutionResult =
        withContext(Dispatchers.IO) {
            snrtClient.resolveStream(channelId)
        }

    suspend fun saveSnrtBackendConfig(enabled: Boolean, backendProxyUrl: String) =
        withContext(Dispatchers.IO) {
            val clean = backendProxyUrl.trim()
            preferences.saveSnrtBackendConfig(enabled, clean)
            snrtClient.updateRuntimeConfig(enabled, clean)
        }

    suspend fun testSnrtBackendProxy(url: String): com.example.data.network.BackendCheckResult =
        snrtClient.testBackendProxy(url)

    suspend fun verifyChannelStatus(channel: ChannelItem): StreamStatus = withContext(Dispatchers.IO) {
        val status = healthChecker.probeStream(
            url = channel.url,
            streamType = channel.streamType,
            isPaidAuthRequired = channel.isPaidAuthRequired,
        )
        channelDao.updateChannelStatus(channel.id, status.wireValue)
        status
    }

    suspend fun markChannelStatus(channelId: String, status: StreamStatus) = withContext(Dispatchers.IO) {
        channelDao.updateChannelStatus(channelId, status.wireValue)
    }

    suspend fun saveCustomChannel(
        id: String?,
        name: String,
        country: String,
        category: String,
        logo: String,
        streamType: String,
        url: String,
        enabled: Boolean = true,
    ): String = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        val cleanCountry = country.trim().ifBlank { "International" }
        val cleanCategory = HiTvCategory.normalize(category)
        val cleanUrl = url.trim()
        val cleanLogo = logo.trim()
        val finalId = id?.takeIf { it.isNotBlank() } ?: "custom_${System.currentTimeMillis()}"
        val searchKey = TextNormalizer.normalize("$cleanName $cleanCountry $cleanCategory")

        channelDao.upsertChannel(
            ChannelEntity(
                id = finalId,
                name = cleanName,
                logo = cleanLogo,
                country = cleanCountry,
                category = cleanCategory,
                streamType = streamType,
                url = cleanUrl,
                enabled = enabled,
                broadcasterGroup = if (cleanCountry.equals("Morocco", ignoreCase = true)) "MOROCCO" else "CUSTOM",
                isPopular = false,
                isPaidAuthRequired = false,
                streamStatus = StreamStatus.NOT_CONFIGURED.wireValue,
                searchKey = searchKey,
                sortOrder = 9999,
            )
        )
        finalId
    }

    suspend fun deleteChannel(channelId: String) = withContext(Dispatchers.IO) {
        channelDao.deleteChannelById(channelId)
    }

    suspend fun deleteBrokenChannels(): Int = withContext(Dispatchers.IO) {
        channelDao.deleteBrokenChannels()
    }

    /**
     * Streams an authorized M3U playlist directly into Room in low-memory chunks.
     */
    suspend fun importM3uFromUrl(m3uUrl: String): Result<Int> = withContext(Dispatchers.IO) {
        val clean = m3uUrl.trim()
        if (!clean.startsWith("https://", ignoreCase = true)) {
            return@withContext Result.failure(IllegalArgumentException("HTTPS M3U URL required"))
        }
        _syncState.value = SyncState.Refreshing
        try {
            val req = Request.Builder().url(clean).header("User-Agent", "HI-TV-Android/2.0").build()
            httpClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) throw IOException("HTTP ${res.code}")
                val body = res.body ?: throw IOException("Empty M3U response")
                val existingCount = channelDao.getTotalRowCount()
                val imported = body.byteStream().use { stream ->
                    M3uPlaylistParser.parseStreaming(
                        inputStream = stream,
                        chunkSize = 400,
                        startingOrder = existingCount,
                        idPrefix = "m3u_",
                        broadcasterGroup = "M3U",
                    ) { chunk ->
                        channelDao.insertBatch(chunk)
                    }
                }
                if (imported == 0) throw IOException("No valid HTTPS entries found in M3U")
                preferences.saveSyncMetadata(System.currentTimeMillis(), existingCount + imported)
                _syncState.value = SyncState.Success(imported, fromRemote = true)
                Result.success(imported)
            }
        } catch (e: Exception) {
            _syncState.value = SyncState.Error(e.message ?: "M3U import failed")
            Result.failure(e)
        }
    }

    suspend fun importM3uFromUri(uri: android.net.Uri): Result<Int> = withContext(Dispatchers.IO) {
        _syncState.value = SyncState.Refreshing
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IOException("Could not open selected M3U file")
            val existingCount = channelDao.getTotalRowCount()
            val imported = input.use { stream ->
                M3uPlaylistParser.parseStreaming(
                    inputStream = stream,
                    chunkSize = 400,
                    startingOrder = existingCount,
                    idPrefix = "m3u_",
                    broadcasterGroup = "M3U",
                ) { chunk ->
                    channelDao.insertBatch(chunk)
                }
            }
            if (imported == 0) throw IOException("No valid HTTPS entries found in M3U file")
            preferences.saveSyncMetadata(System.currentTimeMillis(), existingCount + imported)
            _syncState.value = SyncState.Success(imported, fromRemote = false)
            Result.success(imported)
        } catch (e: Exception) {
            _syncState.value = SyncState.Error(e.message ?: "Local M3U import failed")
            Result.failure(e)
        }
    }

    /**
     * Fetches a single official IPTV-org public playlist lazily using HTTP ETag caching
     * and chunked Room insertion so 5,000+ channels never spike RAM or block the UI.
     */
    suspend fun syncIptvOrgSource(
        source: IptvOrgSource,
        force: Boolean = false,
    ): Result<Int> = withContext(Dispatchers.IO) {
        val lock = syncLocks.getValue(source)
        if (!lock.tryLock()) {
            return@withContext Result.success(0)
        }
        try {
            val meta = preferences.getSourceMeta(source)
            val now = System.currentTimeMillis()
            if (!force && meta.lastSyncMillis > 0L && (now - meta.lastSyncMillis) < source.refreshIntervalMs) {
                return@withContext Result.success(meta.channelCount)
            }

            updateSourceStatus(source) {
                it.copy(isSyncing = true, lastError = null, lastSyncMillis = meta.lastSyncMillis, etag = meta.etag, channelCount = meta.channelCount)
            }

            val reqBuilder = Request.Builder()
                .url(source.url)
                .header("User-Agent", "HI-TV-Android/2.0")
            if (!force && meta.etag.isNotBlank()) {
                reqBuilder.header("If-None-Match", meta.etag)
            }

            httpClient.newCall(reqBuilder.build()).execute().use { res ->
                if (res.code == 304) {
                    preferences.saveSourceSyncMeta(source, now, meta.etag, meta.channelCount)
                    updateSourceStatus(source) {
                        it.copy(isSyncing = false, lastSyncMillis = now, lastError = null)
                    }
                    return@withContext Result.success(meta.channelCount)
                }
                if (!res.isSuccessful) throw IOException("HTTP ${res.code}")
                val body = res.body ?: throw IOException("Empty response")
                val newEtag = res.header("ETag").orEmpty()
                val startOrder = if (source == IptvOrgSource.MOROCCO) 100 else 1000 + (source.ordinal * 2000)
                val parsedCount = body.byteStream().use { stream ->
                    M3uPlaylistParser.parseStreaming(
                        inputStream = stream,
                        chunkSize = 400,
                        startingOrder = startOrder,
                        defaultCountry = source.defaultCountry,
                        idPrefix = "${source.key}_",
                        broadcasterGroup = "IPTV_ORG",
                    ) { chunk ->
                        channelDao.insertBatch(chunk)
                    }
                }

                preferences.saveSourceSyncMeta(source, now, newEtag, parsedCount)
                updateSourceStatus(source) {
                    it.copy(
                        isSyncing = false,
                        lastSyncMillis = now,
                        etag = newEtag,
                        channelCount = parsedCount,
                        lastError = null,
                    )
                }
                _syncState.value = SyncState.Success(parsedCount, fromRemote = true)
                Result.success(parsedCount)
            }
        } catch (e: Exception) {
            val msg = e.message ?: "Sync failed"
            updateSourceStatus(source) { it.copy(isSyncing = false, lastError = msg) }
            Result.failure(e)
        } finally {
            lock.unlock()
        }
    }

    /**
     * Lazy on-demand sync triggered when user navigates to a priority country (MA, FR, DE, ES).
     */
    suspend fun ensureCountrySyncedIfStale(country: String?) {
        val source = IptvOrgSource.forCountry(country) ?: return
        syncIptvOrgSource(source, force = false)
    }

    /**
     * Validates a bounded batch of streams concurrently (default 60) and updates their
     * availability status in Room. Broken links are automatically excluded from working lists.
     */
    suspend fun validateConfiguredStreams(
        country: String? = null,
        maxCount: Int = 60,
    ): Triple<Int, Int, Int> = withContext(Dispatchers.IO) {
        val candidates = channelDao.getChannelsWithUrls(country = country, maxCount = maxCount)
        if (candidates.isEmpty()) return@withContext Triple(0, 0, 0)
        val (live, broken) = healthChecker.probeBatch(
            items = candidates,
            concurrency = 6,
            selector = { Triple(it.url, it.streamType, it.isPaidAuthRequired) },
            onEachResult = { entity, status ->
                channelDao.updateChannelStatus(entity.id, status.wireValue)
            },
        )
        Triple(live, broken, candidates.size)
    }

    /**
     * Re-tests previously UNAVAILABLE streams in case a broadcaster restored its feed.
     */
    suspend fun retestUnavailableStreams(maxCount: Int = 40): Triple<Int, Int, Int> = withContext(Dispatchers.IO) {
        val candidates = channelDao.getBrokenChannels(maxCount = maxCount)
        if (candidates.isEmpty()) return@withContext Triple(0, 0, 0)
        val (live, broken) = healthChecker.probeBatch(
            items = candidates,
            concurrency = 6,
            selector = { Triple(it.url, it.streamType, it.isPaidAuthRequired) },
            onEachResult = { entity, status ->
                channelDao.updateChannelStatus(entity.id, status.wireValue)
            },
        )
        Triple(live, broken, candidates.size)
    }

    /**
     * FAST STARTUP:
     * 1. Hydrate local Room catalog immediately from bundled Moroccan/curated sample if empty.
     * 2. Load cached source metadata from DataStore (0 network wait).
     * 3. Refresh ONLY Morocco (ma.m3u) in the background if stale (>6h or never synced).
     * 4. Never download the 5,000+ Global index.m3u automatically on startup.
     */
    suspend fun bootstrapAndRefresh() = withContext(Dispatchers.IO) {
        if (movieDao.count() == 0) {
            movieDao.insertAll(MovieSeedCatalog.initialMovies)
        }
        if (channelDao.getTotalRowCount() == 0) {
            seedFromBundledSample()
        }
        // Hydrate source statuses and optional SNRT backend proxy config from DataStore
        val prefs = preferences.currentPrefs()
        snrtClient.updateRuntimeConfig(prefs.snrtIntegrationEnabled, prefs.snrtBackendProxyUrl)
        _sourceStatuses.value = IptvOrgSource.entries.associateWith { src ->
            val m = prefs.sourceMeta[src.key]
            PlaylistSourceStatus(
                source = src,
                lastSyncMillis = m?.lastSyncMillis ?: 0L,
                etag = m?.etag.orEmpty(),
                channelCount = m?.channelCount ?: 0,
            )
        }

        // Background refresh ONLY lightweight Morocco playlist if stale
        syncIptvOrgSource(IptvOrgSource.MOROCCO, force = false)

        // Validate up to 20 Moroccan URLs quietly on first sync so working status is accurate
        val maMeta = preferences.getSourceMeta(IptvOrgSource.MOROCCO)
        if (maMeta.channelCount > 0 && channelDao.getChannelsWithUrls("Morocco", 1).isNotEmpty()) {
            validateConfiguredStreams(country = "Morocco", maxCount = 20)
        }

        // Optional custom remote JSON URL (if user configured one)
        if (prefs.remoteJsonUrl.isNotBlank()) {
            refreshFromRemote(prefs.remoteJsonUrl)
        }
    }

    suspend fun seedFromBundledSample(): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val entities = context.assets.open(SAMPLE_ASSET_NAME).use { stream ->
                ChannelJsonParser.parse(stream)
            }
            if (entities.isNotEmpty()) {
                channelDao.insertBatchInChunks(entities)
                val enabledCount = entities.count { it.enabled }
                preferences.saveSyncMetadata(System.currentTimeMillis(), enabledCount)
                _syncState.value = SyncState.Success(count = enabledCount, fromRemote = false)
                true
            } else {
                false
            }
        }.getOrElse { error ->
            _syncState.value = SyncState.Error(error.message ?: "Failed to load sample catalog")
            false
        }
    }

    suspend fun refreshFromRemote(urlOverride: String? = null) = withContext(Dispatchers.IO) {
        val targetUrl = (urlOverride ?: preferences.currentPrefs().remoteJsonUrl).trim()
        if (targetUrl.isBlank()) {
            // If no custom JSON URL is set, refresh Morocco IPTV-org politely
            syncIptvOrgSource(IptvOrgSource.MOROCCO, force = true)
            return@withContext
        }
        if (!targetUrl.startsWith("https://", ignoreCase = true)) {
            _syncState.value = SyncState.Error("HTTPS URL required")
            return@withContext
        }

        _syncState.value = SyncState.Refreshing
        try {
            val request = Request.Builder()
                .url(targetUrl)
                .header("Accept", "application/json")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("HTTP ${response.code}")
                }
                val body = response.body ?: throw IOException("Empty response")
                val parsed = body.byteStream().use { stream ->
                    ChannelJsonParser.parse(stream)
                }
                if (parsed.isEmpty()) {
                    throw IOException("No valid channels in JSON")
                }
                channelDao.insertBatchInChunks(parsed)
                val enabledCount = parsed.count { it.enabled }
                preferences.saveSyncMetadata(System.currentTimeMillis(), enabledCount)
                _syncState.value = SyncState.Success(count = enabledCount, fromRemote = true)
            }
        } catch (e: Exception) {
            _syncState.value = SyncState.Error(e.message ?: "Network error")
        }
    }

    fun clearSyncMessage() {
        if (_syncState.value !is SyncState.Refreshing) {
            _syncState.value = SyncState.Idle
        }
    }

    private fun updateSourceStatus(
        source: IptvOrgSource,
        transform: (PlaylistSourceStatus) -> PlaylistSourceStatus,
    ) {
        _sourceStatuses.update { current ->
            val prev = current[source] ?: PlaylistSourceStatus(source = source)
            current + (source to transform(prev))
        }
    }

    companion object {
        const val SAMPLE_ASSET_NAME = "sample_channels.json"
    }
}
