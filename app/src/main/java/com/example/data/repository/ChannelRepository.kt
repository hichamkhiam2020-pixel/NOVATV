package com.example.data.repository

import com.example.data.local.CachedChannelEntity
import com.example.data.local.ChannelDao
import com.example.data.local.FavoriteChannelDao
import com.example.data.local.FavoriteChannelEntity
import com.example.data.local.PreferencesRepository
import com.example.data.model.CatalogState
import com.example.data.model.CatalogStats
import com.example.data.model.ChannelCategory
import com.example.data.model.StreamAvailability
import com.example.data.model.TvChannel
import com.example.data.network.ChannelMetadata
import com.example.data.network.LiveStreamValidator
import com.example.data.network.LiveValidationResult
import com.example.data.network.M3uParser
import com.example.data.network.OfficialChannelDirectory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit

class ChannelRepository(
    private val channelDao: ChannelDao,
    private val favoriteDao: FavoriteChannelDao,
    private val prefsRepo: PreferencesRepository,
    private val validator: LiveStreamValidator = LiveStreamValidator(),
) {
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .build()

    val favorites: Flow<List<TvChannel>> = favoriteDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val cachedCount: Flow<Int> = channelDao.observeCachedCount()

    suspend fun loadCatalog(forceRefresh: Boolean = false): CatalogState = withContext(Dispatchers.IO) {
        val cachedEntities = channelDao.getAllCached()
        val cachedChannels = cachedEntities.map { it.toDomain() }
        val lastSync = prefsRepo.preferences.first().lastCatalogSyncMillis
        val now = System.currentTimeMillis()
        val hasExpandedCatalog = cachedChannels.size >= 3000 &&
            cachedChannels.any { it.isMorocco } &&
            cachedChannels.any { it.isArabic } &&
            cachedChannels.any { it.isBeinMena }
        val isCacheFresh = hasExpandedCatalog && (now - lastSync) < CACHE_TTL_MS

        if (isCacheFresh && !forceRefresh) {
            return@withContext CatalogState.Success(
                channels = cachedChannels,
                lastUpdatedMillis = lastSync,
                fromCache = true,
                stats = computeStats(cachedChannels, discoveredCount = cachedChannels.size, lastSyncMillis = lastSync),
            )
        }

        try {
            val (moroccoM3u, arabicM3u, sportsM3u, globalM3u, metadataMap) = coroutineScope {
                val maDeferred = async { runCatching { fetchString(IPTV_ORG_MOROCCO_M3U_URL) }.getOrNull() }
                val araDeferred = async { runCatching { fetchString(IPTV_ORG_ARABIC_M3U_URL) }.getOrNull() }
                val sportsDeferred = async { runCatching { fetchString(IPTV_ORG_SPORTS_M3U_URL) }.getOrNull() }
                val globalDeferred = async { runCatching { fetchString(IPTV_ORG_M3U_URL) }.getOrNull() }
                val metaDeferred = async {
                    runCatching {
                        val json = fetchString(IPTV_ORG_CHANNELS_API_URL)
                        M3uParser.parseChannelsJson(json)
                    }.getOrElse { emptyMap<String, ChannelMetadata>() }
                }
                FiveFetchResult(
                    ma = maDeferred.await(),
                    ara = araDeferred.await(),
                    sports = sportsDeferred.await(),
                    global = globalDeferred.await(),
                    meta = metaDeferred.await(),
                )
            }

            if (moroccoM3u == null && arabicM3u == null && sportsM3u == null && globalM3u == null) {
                return@withContext if (cachedChannels.isNotEmpty()) {
                    CatalogState.Success(
                        channels = cachedChannels,
                        lastUpdatedMillis = lastSync,
                        fromCache = true,
                        warning = "Offline — showing cached directory.",
                        stats = computeStats(cachedChannels, discoveredCount = cachedChannels.size, lastSyncMillis = lastSync),
                    )
                } else {
                    val officialOnly = OfficialChannelDirectory.mergeWithOfficialDirectory(emptyList())
                    CatalogState.Success(
                        channels = officialOnly,
                        lastUpdatedMillis = now,
                        fromCache = false,
                        warning = "Could not reach IPTV-org playlists. Showing official broadcaster portals.",
                        stats = computeStats(officialOnly, discoveredCount = officialOnly.size, lastSyncMillis = now),
                    )
                }
            }

            val parsedMorocco = moroccoM3u?.let {
                M3uParser.parseM3u(it, metadataMap, maxChannels = 500, forceCountryCode = "MA")
            }.orEmpty()
            val parsedArabic = arabicM3u?.let {
                M3uParser.parseM3u(it, metadataMap, maxChannels = 2500, forceArabic = true)
            }.orEmpty()
            val parsedSports = sportsM3u?.let {
                M3uParser.parseM3u(it, metadataMap, maxChannels = 2500, forceCategory = ChannelCategory.SPORTS)
            }.orEmpty()
            val parsedGlobal = globalM3u?.let {
                M3uParser.parseM3u(it, metadataMap, maxChannels = 12000)
            }.orEmpty()

            val totalDiscovered = parsedMorocco.size + parsedArabic.size + parsedSports.size + parsedGlobal.size

            val mergedStreams = M3uParser.mergeUniquePlaylists(
                morocco = parsedMorocco,
                arabic = parsedArabic,
                sports = parsedSports,
                global = parsedGlobal,
                maxUnique = 12000,
            )

            val finalCatalog = OfficialChannelDirectory.mergeWithOfficialDirectory(mergedStreams)

            // Preserve recent live validation probes across catalog refreshes
            val previousById = cachedChannels.associateBy { it.id }
            val preserved = finalCatalog.map { ch ->
                val prev = previousById[ch.id]
                if (prev != null && prev.lastCheckedMillis > 0L && (now - prev.lastCheckedMillis) < VALIDATION_PRESERVE_MS && ch.streamUrl.isNotBlank()) {
                    ch.copy(
                        availability = prev.availability,
                        streamQuality = ch.streamQuality ?: prev.streamQuality,
                        isVodOrDelayed = prev.isVodOrDelayed,
                        liveProgramDateTimeMillis = prev.liveProgramDateTimeMillis,
                        statusDetail = prev.statusDetail,
                        lastCheckedMillis = prev.lastCheckedMillis,
                    )
                } else {
                    ch
                }
            }

            channelDao.replaceCatalogInBatches(preserved.map { it.toEntity() }, batchSize = 500)
            prefsRepo.setLastCatalogSync(now)

            val stats = computeStats(preserved, discoveredCount = totalDiscovered, lastSyncMillis = now)

            CatalogState.Success(
                channels = preserved,
                lastUpdatedMillis = now,
                fromCache = false,
                warning = if (globalM3u == null) "Global index temporarily unavailable; regional playlists loaded." else null,
                stats = stats,
            )
        } catch (e: IOException) {
            if (cachedChannels.isNotEmpty()) {
                CatalogState.Success(
                    channels = cachedChannels,
                    lastUpdatedMillis = lastSync,
                    fromCache = true,
                    warning = e.localizedMessage ?: "Offline",
                    stats = computeStats(cachedChannels, discoveredCount = cachedChannels.size, lastSyncMillis = lastSync),
                )
            } else {
                CatalogState.Error(e.localizedMessage ?: "Network error")
            }
        } catch (e: Exception) {
            if (cachedChannels.isNotEmpty()) {
                CatalogState.Success(
                    channels = cachedChannels,
                    lastUpdatedMillis = lastSync,
                    fromCache = true,
                    warning = e.localizedMessage,
                    stats = computeStats(cachedChannels, discoveredCount = cachedChannels.size, lastSyncMillis = lastSync),
                )
            } else {
                CatalogState.Error(e.localizedMessage ?: "Failed to parse catalog")
            }
        }
    }

    suspend fun validateChannelLiveStatus(channel: TvChannel): LiveValidationResult =
        withContext(Dispatchers.IO) {
            val result = validator.validate(channel)
            if (channel.streamUrl.isNotBlank()) {
                channelDao.updateLiveStatus(
                    channelId = channel.id,
                    availability = result.availability.name,
                    streamQuality = result.streamQuality,
                    isVodOrDelayed = result.isVodOrDelayed,
                    liveProgramDateTimeMillis = result.liveProgramDateTimeMillis,
                    statusDetail = result.statusDetail,
                    checkedAtMillis = result.checkedAtMillis,
                )
            }
            result
        }

    fun computeStats(
        channels: List<TvChannel>,
        discoveredCount: Int = channels.size,
        lastSyncMillis: Long = 0L,
        lastMonitoredMillis: Long = 0L,
    ): CatalogStats {
        var arabic = 0
        var sports = 0
        var morocco = 0
        var playable = 0
        var verifiedLive = 0
        var unavailable = 0
        var authorized = 0
        var externalApp = 0

        for (ch in channels) {
            if (ch.isArabic) arabic++
            if (ch.category == ChannelCategory.SPORTS || ch.isBeinMena) sports++
            if (ch.isMorocco) morocco++
            if (ch.hasPlayableUrl) playable++
            if (ch.availability == StreamAvailability.VERIFIED_LIVE && !ch.isVodOrDelayed) verifiedLive++
            if (ch.availability == StreamAvailability.OFFLINE ||
                ch.availability == StreamAvailability.BROKEN_STREAM ||
                ch.availability == StreamAvailability.REGION_RESTRICTED ||
                ch.availability == StreamAvailability.HTTP_BLOCKED
            ) unavailable++
            if (ch.isAuthorizedForRedistribution) authorized++
            if (ch.requiresExternalApp) externalApp++
        }

        return CatalogStats(
            totalDiscovered = discoveredCount,
            totalUnique = channels.size,
            totalArabic = arabic,
            totalSports = sports,
            totalMorocco = morocco,
            totalPlayable = playable,
            totalVerifiedLive = verifiedLive,
            totalUnavailable = unavailable,
            totalAuthorizedForRedistribution = authorized,
            totalExternalAppRequired = externalApp,
            lastSyncMillis = lastSyncMillis,
            lastMonitoredMillis = lastMonitoredMillis,
        )
    }

    suspend fun toggleFavorite(channel: TvChannel) {
        if (favoriteDao.exists(channel.id)) {
            favoriteDao.deleteById(channel.id)
        } else {
            favoriteDao.upsert(channel.toFavoriteEntity())
        }
    }

    suspend fun removeFavorite(channelId: String) {
        favoriteDao.deleteById(channelId)
    }

    suspend fun clearCache() {
        channelDao.clearCached()
        prefsRepo.setLastCatalogSync(0L)
    }

    private fun fetchString(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "NOVATV/1.0 Android")
            .build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
            return resp.body?.string().orEmpty()
        }
    }

    private data class FiveFetchResult(
        val ma: String?,
        val ara: String?,
        val sports: String?,
        val global: String?,
        val meta: Map<String, ChannelMetadata>,
    )

    private fun CachedChannelEntity.toDomain() = TvChannel(
        id = id,
        name = name,
        logoUrl = logoUrl,
        streamUrl = streamUrl,
        category = ChannelCategory.fromKey(categoryKey),
        rawGroupTitle = rawGroupTitle,
        countryCode = countryCode,
        countryName = countryName,
        language = language,
        isHttps = isHttps,
        availability = StreamAvailability.fromStored(availability),
        nameArabic = nameArabic,
        streamQuality = streamQuality,
        isMorocco = isMorocco || countryCode.equals("MA", ignoreCase = true),
        isArabic = isArabic || language.equals("Arabic", ignoreCase = true),
        isBeinMena = isBeinMena,
        isOfficialBroadcaster = isOfficialBroadcaster,
        isAuthorizedForRedistribution = isAuthorizedForRedistribution,
        isVodOrDelayed = isVodOrDelayed,
        sportsSubCategory = sportsSubCategory,
        arabicSubCategory = arabicSubCategory,
        rightsNote = rightsNote,
        officialWebUrl = officialWebUrl,
        officialAppPackage = officialAppPackage,
        sourceReferer = sourceReferer,
        sourceUserAgent = sourceUserAgent,
        lastCheckedMillis = lastCheckedMillis,
        liveProgramDateTimeMillis = liveProgramDateTimeMillis,
        statusDetail = statusDetail,
    )

    private fun TvChannel.toEntity() = CachedChannelEntity(
        id = id,
        name = name,
        logoUrl = logoUrl,
        streamUrl = streamUrl,
        categoryKey = category.key,
        rawGroupTitle = rawGroupTitle,
        countryCode = countryCode,
        countryName = countryName,
        language = language,
        isHttps = isHttps,
        availability = availability.name,
        nameArabic = nameArabic,
        streamQuality = streamQuality,
        isMorocco = isMorocco,
        isArabic = isArabic,
        isBeinMena = isBeinMena,
        isOfficialBroadcaster = isOfficialBroadcaster,
        isAuthorizedForRedistribution = isAuthorizedForRedistribution,
        isVodOrDelayed = isVodOrDelayed,
        sportsSubCategory = sportsSubCategory,
        arabicSubCategory = arabicSubCategory,
        rightsNote = rightsNote,
        officialWebUrl = officialWebUrl,
        officialAppPackage = officialAppPackage,
        sourceReferer = sourceReferer,
        sourceUserAgent = sourceUserAgent,
        lastCheckedMillis = lastCheckedMillis,
        liveProgramDateTimeMillis = liveProgramDateTimeMillis,
        statusDetail = statusDetail,
    )

    private fun FavoriteChannelEntity.toDomain() = TvChannel(
        id = id,
        name = name,
        logoUrl = logoUrl,
        streamUrl = streamUrl,
        category = ChannelCategory.fromKey(categoryKey),
        rawGroupTitle = rawGroupTitle,
        countryCode = countryCode,
        countryName = countryName,
        language = language,
        isHttps = isHttps,
        availability = StreamAvailability.fromStored(availability),
        nameArabic = nameArabic,
        streamQuality = streamQuality,
        isMorocco = isMorocco || countryCode.equals("MA", ignoreCase = true),
        isArabic = isArabic || language.equals("Arabic", ignoreCase = true),
        isBeinMena = isBeinMena,
        isOfficialBroadcaster = isOfficialBroadcaster,
        isAuthorizedForRedistribution = isAuthorizedForRedistribution,
        officialWebUrl = officialWebUrl,
        officialAppPackage = officialAppPackage,
        sourceReferer = sourceReferer,
        sourceUserAgent = sourceUserAgent,
    )

    private fun TvChannel.toFavoriteEntity() = FavoriteChannelEntity(
        id = id,
        name = name,
        logoUrl = logoUrl,
        streamUrl = streamUrl,
        categoryKey = category.key,
        rawGroupTitle = rawGroupTitle,
        countryCode = countryCode,
        countryName = countryName,
        language = language,
        isHttps = isHttps,
        nameArabic = nameArabic,
        streamQuality = streamQuality,
        isMorocco = isMorocco,
        isArabic = isArabic,
        isBeinMena = isBeinMena,
        isOfficialBroadcaster = isOfficialBroadcaster,
        isAuthorizedForRedistribution = isAuthorizedForRedistribution,
        officialWebUrl = officialWebUrl,
        officialAppPackage = officialAppPackage,
        sourceReferer = sourceReferer,
        sourceUserAgent = sourceUserAgent,
        availability = availability.name,
    )

    companion object {
        const val IPTV_ORG_M3U_URL = "https://iptv-org.github.io/iptv/index.m3u"
        const val IPTV_ORG_ARABIC_M3U_URL = "https://iptv-org.github.io/iptv/languages/ara.m3u"
        const val IPTV_ORG_SPORTS_M3U_URL = "https://iptv-org.github.io/iptv/categories/sports.m3u"
        const val IPTV_ORG_MOROCCO_M3U_URL = "https://iptv-org.github.io/iptv/countries/ma.m3u"
        const val IPTV_ORG_CHANNELS_API_URL = "https://iptv-org.github.io/api/channels.json"
        private const val CACHE_TTL_MS = 6L * 60L * 60L * 1000L
        private const val VALIDATION_PRESERVE_MS = 20L * 60L * 1000L
    }
}
