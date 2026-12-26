package com.example.data.network

import com.example.data.model.StreamAvailability
import com.example.data.model.TvChannel
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

data class LiveValidationResult(
    val availability: StreamAvailability,
    val streamQuality: String? = null,
    val isVodOrDelayed: Boolean = false,
    val liveProgramDateTimeMillis: Long? = null,
    val statusDetail: String? = null,
    val checkedAtMillis: Long = System.currentTimeMillis(),
)

/**
 * Validates HLS (.m3u8) live streams strictly against real manifest & segment evidence:
 * - Never labels HTTP-200-only, untested, VOD, ended (#EXT-X-ENDLIST), or >=30m delayed streams as VERIFIED_LIVE.
 * - Probes the latest media segment URL inside live playlists to detect broken/unavailable segments.
 * - Detects DRM tags and geo-restriction / subscription HTTP codes without bypassing them.
 * - Extracts stream resolution quality from #EXT-X-STREAM-INF when available.
 * - Retries transient network failures once with backoff.
 */
class LiveStreamValidator(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(7, TimeUnit.SECONDS)
        .followRedirects(true)
        .build(),
) {

    suspend fun validate(channel: TvChannel): LiveValidationResult {
        val now = System.currentTimeMillis()
        if (channel.availability == StreamAvailability.SUBSCRIPTION_REQUIRED && channel.streamUrl.isBlank()) {
            return LiveValidationResult(
                availability = StreamAvailability.SUBSCRIPTION_REQUIRED,
                statusDetail = channel.statusDetail ?: "Subscription required",
                checkedAtMillis = now,
            )
        }
        if (channel.availability == StreamAvailability.NOT_AUTHORIZED && channel.streamUrl.isBlank()) {
            return LiveValidationResult(
                availability = StreamAvailability.NOT_AUTHORIZED,
                statusDetail = channel.statusDetail ?: "Not authorized for redistribution",
                checkedAtMillis = now,
            )
        }
        if (channel.streamUrl.isBlank()) {
            return LiveValidationResult(
                availability = StreamAvailability.OFFLINE,
                statusDetail = channel.statusDetail ?: "No public live stream URL available",
                checkedAtMillis = now,
            )
        }
        if (!channel.isHttps) {
            return LiveValidationResult(
                availability = StreamAvailability.HTTP_BLOCKED,
                statusDetail = "Insecure HTTP blocked by Android network policy",
                checkedAtMillis = now,
            )
        }

        var lastError: IOException? = null
        for (attempt in 0..1) {
            try {
                return inspectUrl(channel, channel.streamUrl, depth = 0, now = now)
            } catch (e: IOException) {
                lastError = e
                if (attempt == 0) delay(500L)
            } catch (e: Exception) {
                return LiveValidationResult(
                    availability = StreamAvailability.BROKEN_STREAM,
                    statusDetail = e.localizedMessage ?: "Validation error",
                    checkedAtMillis = now,
                )
            }
        }

        return LiveValidationResult(
            availability = StreamAvailability.OFFLINE,
            statusDetail = lastError?.localizedMessage ?: "Connection failed",
            checkedAtMillis = now,
        )
    }

    private fun inspectUrl(
        channel: TvChannel,
        url: String,
        depth: Int,
        now: Long,
    ): LiveValidationResult {
        if (depth > 2) {
            return LiveValidationResult(
                availability = StreamAvailability.BROKEN_STREAM,
                statusDetail = "Too many playlist redirects",
                checkedAtMillis = now,
            )
        }
        if (!url.startsWith("https://", ignoreCase = true)) {
            return LiveValidationResult(
                availability = StreamAvailability.HTTP_BLOCKED,
                statusDetail = "Variant playlist uses insecure HTTP",
                checkedAtMillis = now,
            )
        }

        val reqBuilder = buildRequest(url, channel)
        client.newCall(reqBuilder.build()).execute().use { resp ->
            when (resp.code) {
                401, 402 -> return LiveValidationResult(
                    availability = StreamAvailability.SUBSCRIPTION_REQUIRED,
                    statusDetail = "HTTP ${resp.code} authorization required",
                    checkedAtMillis = now,
                )
                403, 451 -> return LiveValidationResult(
                    availability = StreamAvailability.REGION_RESTRICTED,
                    statusDetail = "HTTP ${resp.code} region or access restricted",
                    checkedAtMillis = now,
                )
                404, 410, in 500..599 -> return LiveValidationResult(
                    availability = StreamAvailability.OFFLINE,
                    statusDetail = "HTTP ${resp.code} stream offline",
                    checkedAtMillis = now,
                )
                !in 200..299 -> return LiveValidationResult(
                    availability = StreamAvailability.BROKEN_STREAM,
                    statusDetail = "HTTP ${resp.code}",
                    checkedAtMillis = now,
                )
            }

            val contentType = resp.header("Content-Type").orEmpty().lowercase(Locale.US)
            val isM3uUrl = url.lowercase(Locale.US).contains(".m3u8") ||
                contentType.contains("mpegurl") ||
                contentType.contains("m3u")

            if (!isM3uUrl) {
                return if (contentType.startsWith("video/")) {
                    LiveValidationResult(
                        availability = StreamAvailability.PLAYABLE_UNVERIFIED,
                        statusDetail = "Direct stream reachable; live status unverified",
                        checkedAtMillis = now,
                    )
                } else {
                    LiveValidationResult(
                        availability = StreamAvailability.BROKEN_STREAM,
                        statusDetail = "Endpoint did not return a compatible live media playlist",
                        checkedAtMillis = now,
                    )
                }
            }

            val bodyText = readLimitedBody(resp.body?.string().orEmpty())
            if (!bodyText.contains("#EXTM3U", ignoreCase = true)) {
                return LiveValidationResult(
                    availability = StreamAvailability.BROKEN_STREAM,
                    statusDetail = "Invalid or empty HLS manifest",
                    checkedAtMillis = now,
                )
            }

            val upper = bodyText.uppercase(Locale.US)
            if (upper.contains("WIDEVINE") || upper.contains("FAIRPLAY") || upper.contains("PLAYREADY") ||
                upper.contains("METHOD=SAMPLE-AES")
            ) {
                return LiveValidationResult(
                    availability = StreamAvailability.SUBSCRIPTION_REQUIRED,
                    statusDetail = "DRM-protected stream — use official broadcaster app",
                    checkedAtMillis = now,
                )
            }

            // Master playlist -> inspect highest/first variant
            if (upper.contains("#EXT-X-STREAM-INF")) {
                val bestQuality = extractBestQuality(bodyText)
                val firstVariant = extractFirstVariantUrl(bodyText, url)
                return if (firstVariant != null) {
                    val nested = inspectUrl(channel, firstVariant, depth + 1, now)
                    nested.copy(streamQuality = nested.streamQuality ?: bestQuality)
                } else {
                    LiveValidationResult(
                        availability = StreamAvailability.BROKEN_STREAM,
                        streamQuality = bestQuality,
                        statusDetail = "No playable HLS variant found",
                        checkedAtMillis = now,
                    )
                }
            }

            // Media playlist: reject VOD / ended / recorded streams
            val isVod = upper.contains("#EXT-X-PLAYLIST-TYPE:VOD") || upper.contains("#EXT-X-ENDLIST")
            if (isVod) {
                return LiveValidationResult(
                    availability = StreamAvailability.BROKEN_STREAM,
                    isVodOrDelayed = true,
                    statusDetail = "VOD / recorded playlist (not live)",
                    checkedAtMillis = now,
                )
            }

            val segmentUrls = extractSegmentUrls(bodyText, url)
            if (segmentUrls.isEmpty()) {
                return LiveValidationResult(
                    availability = StreamAvailability.OFFLINE,
                    statusDetail = "No active live segments",
                    checkedAtMillis = now,
                )
            }

            // Reject streams delayed >= 30 minutes when program-date-time is provided
            val programTimeMillis = extractLatestProgramDateTime(bodyText)
            if (programTimeMillis != null) {
                val lagMillis = now - programTimeMillis
                if (lagMillis >= MAX_LIVE_LAG_MS) {
                    val lagMinutes = (lagMillis / 60_000L).coerceAtLeast(30L)
                    return LiveValidationResult(
                        availability = StreamAvailability.BROKEN_STREAM,
                        isVodOrDelayed = true,
                        liveProgramDateTimeMillis = programTimeMillis,
                        statusDetail = "Delayed ~${lagMinutes}m (not genuine live)",
                        checkedAtMillis = now,
                    )
                }
            }

            // Verify latest segment reachability so we never trust HTTP 200 on the playlist alone
            val latestSegment = segmentUrls.last()
            val segmentOk = if (latestSegment.startsWith("https://", ignoreCase = true)) {
                probeSegment(channel, latestSegment)
            } else {
                false
            }

            return if (segmentOk) {
                LiveValidationResult(
                    availability = StreamAvailability.VERIFIED_LIVE,
                    isVodOrDelayed = false,
                    liveProgramDateTimeMillis = programTimeMillis,
                    statusDetail = "Manifest & live segment verified (normal streaming delay applies)",
                    checkedAtMillis = now,
                )
            } else {
                LiveValidationResult(
                    availability = StreamAvailability.BROKEN_STREAM,
                    isVodOrDelayed = false,
                    liveProgramDateTimeMillis = programTimeMillis,
                    statusDetail = "Live playlist responded, but media segment failed",
                    checkedAtMillis = now,
                )
            }
        }
    }

    private fun probeSegment(channel: TvChannel, segmentUrl: String): Boolean {
        val headReq = buildRequest(segmentUrl, channel).head().build()
        val headOk = runCatching {
            client.newCall(headReq).execute().use { resp ->
                if (resp.code in 200..299) return@use true
                if (resp.code == 405) return@use null
                false
            }
        }.getOrNull()
        if (headOk != null) return headOk

        // Fallback ranged GET if CDN rejects HEAD
        val getReq = buildRequest(segmentUrl, channel)
            .header("Range", "bytes=0-511")
            .get()
            .build()
        return runCatching {
            client.newCall(getReq).execute().use { it.code in 200..299 || it.code == 206 }
        }.getOrDefault(false)
    }

    private fun buildRequest(url: String, channel: TvChannel): Request.Builder {
        val b = Request.Builder()
            .url(url)
            .header("User-Agent", channel.sourceUserAgent?.ifBlank { null } ?: DEFAULT_UA)
        channel.sourceReferer?.takeIf { it.isNotBlank() }?.let { b.header("Referer", it) }
        return b
    }

    private fun readLimitedBody(raw: String): String =
        if (raw.length > 65_536) raw.substring(0, 65_536) else raw

    private fun extractBestQuality(masterPlaylist: String): String? {
        val resRegex = Regex("""RESOLUTION=(\d+)x(\d+)""", RegexOption.IGNORE_CASE)
        var maxHeight = 0
        for (m in resRegex.findAll(masterPlaylist)) {
            val h = m.groupValues[2].toIntOrNull() ?: continue
            if (h > maxHeight) maxHeight = h
        }
        return when {
            maxHeight >= 2160 -> "4K"
            maxHeight >= 1080 -> "1080p"
            maxHeight >= 720 -> "720p"
            maxHeight >= 540 -> "540p"
            maxHeight >= 480 -> "480p"
            maxHeight >= 360 -> "360p"
            maxHeight > 0 -> "${maxHeight}p"
            else -> null
        }
    }

    private fun extractFirstVariantUrl(masterPlaylist: String, baseUrl: String): String? {
        val lines = masterPlaylist.lines().map { it.trim() }
        var expectUri = false
        for (line in lines) {
            if (line.startsWith("#EXT-X-STREAM-INF", ignoreCase = true)) {
                expectUri = true
            } else if (expectUri && line.isNotEmpty() && !line.startsWith("#")) {
                return resolveUrl(baseUrl, line)
            }
        }
        return null
    }

    private fun extractSegmentUrls(mediaPlaylist: String, baseUrl: String): List<String> {
        val segments = ArrayList<String>()
        var expectSegment = false
        for (raw in mediaPlaylist.lineSequence()) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            if (line.startsWith("#EXTINF:", ignoreCase = true)) {
                expectSegment = true
            } else if (expectSegment && !line.startsWith("#")) {
                segments.add(resolveUrl(baseUrl, line))
                expectSegment = false
            }
        }
        return segments
    }

    private fun resolveUrl(baseUrl: String, relativeOrAbs: String): String {
        if (relativeOrAbs.startsWith("http://", ignoreCase = true) ||
            relativeOrAbs.startsWith("https://", ignoreCase = true)
        ) {
            return relativeOrAbs
        }
        return runCatching {
            java.net.URI(baseUrl).resolve(relativeOrAbs).toString()
        }.getOrDefault(relativeOrAbs)
    }

    private fun extractLatestProgramDateTime(mediaPlaylist: String): Long? {
        val regex = Regex("""#EXT-X-PROGRAM-DATE-TIME:([^\r\n]+)""", RegexOption.IGNORE_CASE)
        var latest: Long? = null
        for (m in regex.findAll(mediaPlaylist)) {
            val parsed = parseIsoDateTime(m.groupValues[1].trim()) ?: continue
            if (latest == null || parsed > latest) latest = parsed
        }
        return latest
    }

    private fun parseIsoDateTime(value: String): Long? {
        val normalized = value.replace("Z", "+0000")
            .replace(Regex("""([+-]\d{2}):(\d{2})$"""), "$1$2")
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd'T'HH:mm:ssZ",
        )
        for (p in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(p, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(normalized)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    companion object {
        private const val DEFAULT_UA = "NOVATV/1.0 Android"
        private const val MAX_LIVE_LAG_MS = 30L * 60L * 1000L
    }
}
