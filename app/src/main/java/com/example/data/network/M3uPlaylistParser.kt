package com.example.data.network

import com.example.data.local.ChannelEntity
import com.example.data.model.HiTvCategory
import com.example.data.model.StreamStatus
import com.example.data.model.StreamType
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.StandardCharsets

/**
 * Low-memory streaming parser for authorized M3U / M3U8 playlists (including IPTV-org 5,000+ lists).
 *
 * Key properties:
 * - Reads line-by-line and emits batches via [onChunk] so the full playlist is never held in RAM.
 * - Extracts tvg-id, tvg-name, tvg-logo, tvg-country, ISO suffix from tvg-id (e.g. ".ma"),
 *   and group-title (splitting ";" multi-tags used by IPTV-org).
 * - Filters out non-HTTPS cleartext URLs to stay compliant with Android Network Security Policy.
 * - Never marks untested channels as LIVE — every imported channel starts as NOT_CONFIGURED
 *   until verified by StreamHealthChecker or real ExoPlayer playback.
 */
object M3uPlaylistParser {

    private val attrRegex = Regex("""([a-zA-Z0-9_-]+)="([^"]*)"""")
    private val tvgIdCountryRegex = Regex("""\.([a-zA-Z]{2})(?:@[a-zA-Z0-9]+)?$""")

    fun parse(
        inputStream: InputStream,
        startingOrder: Int = 0,
        defaultCountry: String? = null,
        idPrefix: String = "m3u_",
        broadcasterGroup: String = "M3U",
    ): List<ChannelEntity> {
        val all = ArrayList<ChannelEntity>(256)
        parseInternal(
            inputStream = inputStream,
            chunkSize = 500,
            startingOrder = startingOrder,
            defaultCountry = defaultCountry,
            idPrefix = idPrefix,
            broadcasterGroup = broadcasterGroup,
            onChunk = { chunk -> all.addAll(chunk) },
        )
        return all
    }

    /**
     * Parses [inputStream] in a single streaming pass and calls [onChunk] every [chunkSize]
     * channels so very large playlists (10,000+ channels) stay fast and constant-RAM on entry-level phones.
     *
     * @return total number of valid HTTPS channels emitted.
     */
    suspend fun parseStreaming(
        inputStream: InputStream,
        chunkSize: Int = 400,
        startingOrder: Int = 0,
        defaultCountry: String? = null,
        idPrefix: String = "m3u_",
        broadcasterGroup: String = "M3U",
        onChunk: suspend (List<ChannelEntity>) -> Unit,
    ): Int {
        val buffer = ArrayList<ChannelEntity>(chunkSize)
        val seenIds = HashSet<String>(512)
        val seenUrls = HashSet<String>(512)

        var pendingName = ""
        var pendingLogo = ""
        var pendingCountry = defaultCountry.orEmpty()
        var pendingCategory = HiTvCategory.GENERAL.key
        var pendingId = ""
        var order = startingOrder
        var totalEmitted = 0

        BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8), 16 * 1024).use { reader ->
            var rawLine = reader.readLine()
            while (rawLine != null) {
                val line = rawLine.trim()
                if (line.startsWith("#EXTINF", ignoreCase = true)) {
                    var tvgId = ""
                    var tvgName = ""
                    var tvgLogo = ""
                    var tvgCountry = ""
                    var groupTitle = ""

                    attrRegex.findAll(line).forEach { match ->
                        when (match.groupValues[1].lowercase()) {
                            "tvg-id" -> tvgId = match.groupValues[2].trim()
                            "tvg-name" -> tvgName = match.groupValues[2].trim()
                            "tvg-logo" -> tvgLogo = match.groupValues[2].trim()
                            "tvg-country" -> tvgCountry = match.groupValues[2].trim()
                            "group-title" -> groupTitle = match.groupValues[2].trim()
                        }
                    }

                    val commaIdx = line.lastIndexOf(',')
                    val titleAfterComma = if (commaIdx >= 0 && commaIdx + 1 < line.length) {
                        line.substring(commaIdx + 1).trim()
                    } else {
                        ""
                    }

                    pendingId = tvgId
                    pendingName = tvgName.ifBlank { titleAfterComma }
                    pendingLogo = if (tvgLogo.startsWith("https://", ignoreCase = true)) tvgLogo else ""
                    pendingCategory = parseIptvOrgCategory(groupTitle)
                    pendingCountry = resolveCountry(
                        defaultCountry = defaultCountry,
                        tvgCountry = tvgCountry,
                        tvgId = tvgId,
                        groupTitle = groupTitle,
                    )
                } else if (line.isNotEmpty() && !line.startsWith("#")) {
                    val isHttps = line.startsWith("https://", ignoreCase = true)
                    val safeUrl = line.trim()
                    if (isHttps && seenUrls.add(safeUrl)) {
                        val finalName = pendingName.ifBlank { "Channel ${order + 1}" }
                        val rawKey = pendingId.ifBlank { Integer.toHexString(safeUrl.hashCode()) }
                        val finalId = "$idPrefix${sanitizeId(rawKey)}"
                        if (seenIds.add(finalId)) {
                            val streamType = detectStreamType(safeUrl)
                            val isMorocco = pendingCountry.equals("Morocco", ignoreCase = true)
                            val finalSortOrder = if (isMorocco) {
                                100 + (order - startingOrder)
                            } else {
                                order
                            }
                            val searchKey = TextNormalizer.normalize(
                                "$finalName $pendingCountry $pendingCategory $broadcasterGroup"
                            )
                            buffer.add(
                                ChannelEntity(
                                    id = finalId,
                                    name = finalName,
                                    logo = pendingLogo,
                                    country = pendingCountry,
                                    category = pendingCategory,
                                    streamType = streamType,
                                    url = safeUrl,
                                    enabled = true,
                                    broadcasterGroup = broadcasterGroup,
                                    isPopular = false,
                                    isPaidAuthRequired = false,
                                    streamStatus = StreamStatus.NOT_CONFIGURED.wireValue,
                                    searchKey = searchKey,
                                    sortOrder = finalSortOrder,
                                )
                            )
                            order++
                            totalEmitted++
                            if (buffer.size >= chunkSize) {
                                onChunk(buffer.toList())
                                buffer.clear()
                            }
                        }
                    }
                    pendingName = ""
                    pendingLogo = ""
                    pendingCountry = defaultCountry.orEmpty()
                    pendingCategory = HiTvCategory.GENERAL.key
                    pendingId = ""
                }
                rawLine = reader.readLine()
            }
        }

        if (buffer.isNotEmpty()) {
            onChunk(buffer.toList())
            buffer.clear()
        }
        return totalEmitted
    }

    private fun parseInternal(
        inputStream: InputStream,
        chunkSize: Int,
        startingOrder: Int,
        defaultCountry: String?,
        idPrefix: String,
        broadcasterGroup: String,
        onChunk: (List<ChannelEntity>) -> Unit,
    ): Int {
        val buffer = ArrayList<ChannelEntity>(chunkSize)
        val seenIds = HashSet<String>(256)
        val seenUrls = HashSet<String>(256)
        var pendingName = ""
        var pendingLogo = ""
        var pendingCountry = defaultCountry.orEmpty()
        var pendingCategory = HiTvCategory.GENERAL.key
        var pendingId = ""
        var order = startingOrder
        var total = 0

        BufferedReader(InputStreamReader(inputStream, StandardCharsets.UTF_8), 8 * 1024).use { reader ->
            var rawLine = reader.readLine()
            while (rawLine != null) {
                val line = rawLine.trim()
                if (line.startsWith("#EXTINF", ignoreCase = true)) {
                    var tvgId = ""
                    var tvgName = ""
                    var tvgLogo = ""
                    var tvgCountry = ""
                    var groupTitle = ""
                    attrRegex.findAll(line).forEach { match ->
                        when (match.groupValues[1].lowercase()) {
                            "tvg-id" -> tvgId = match.groupValues[2].trim()
                            "tvg-name" -> tvgName = match.groupValues[2].trim()
                            "tvg-logo" -> tvgLogo = match.groupValues[2].trim()
                            "tvg-country" -> tvgCountry = match.groupValues[2].trim()
                            "group-title" -> groupTitle = match.groupValues[2].trim()
                        }
                    }
                    val commaIdx = line.lastIndexOf(',')
                    val title = if (commaIdx >= 0 && commaIdx + 1 < line.length) line.substring(commaIdx + 1).trim() else ""
                    pendingId = tvgId
                    pendingName = tvgName.ifBlank { title }
                    pendingLogo = if (tvgLogo.startsWith("https://", ignoreCase = true)) tvgLogo else ""
                    pendingCategory = parseIptvOrgCategory(groupTitle)
                    pendingCountry = resolveCountry(defaultCountry, tvgCountry, tvgId, groupTitle)
                } else if (line.isNotEmpty() && !line.startsWith("#")) {
                    if (line.startsWith("https://", ignoreCase = true) && seenUrls.add(line)) {
                        val finalName = pendingName.ifBlank { "Channel ${order + 1}" }
                        val finalId = "$idPrefix${sanitizeId(pendingId.ifBlank { Integer.toHexString(line.hashCode()) })}"
                        if (seenIds.add(finalId)) {
                            val searchKey = TextNormalizer.normalize("$finalName $pendingCountry $pendingCategory $broadcasterGroup")
                            buffer.add(
                                ChannelEntity(
                                    id = finalId, name = finalName, logo = pendingLogo,
                                    country = pendingCountry, category = pendingCategory,
                                    streamType = detectStreamType(line), url = line, enabled = true,
                                    broadcasterGroup = broadcasterGroup, isPopular = false,
                                    isPaidAuthRequired = false, streamStatus = StreamStatus.NOT_CONFIGURED.wireValue,
                                    searchKey = searchKey, sortOrder = order,
                                )
                            )
                            order++; total++
                            if (buffer.size >= chunkSize) { onChunk(buffer.toList()); buffer.clear() }
                        }
                    }
                    pendingName = ""; pendingLogo = ""; pendingCountry = defaultCountry.orEmpty()
                    pendingCategory = HiTvCategory.GENERAL.key; pendingId = ""
                }
                rawLine = reader.readLine()
            }
        }
        if (buffer.isNotEmpty()) onChunk(buffer.toList())
        return total
    }

    private fun sanitizeId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(80)

    private fun detectStreamType(url: String): String {
        val lower = url.lowercase()
        return when {
            lower.contains("youtube.com") || lower.contains("youtu.be") -> StreamType.YOUTUBE.wireValue
            else -> StreamType.HLS.wireValue
        }
    }

    private fun parseIptvOrgCategory(groupTitle: String): String {
        if (groupTitle.isBlank()) return HiTvCategory.GENERAL.key
        val parts = groupTitle.split(';', ',', '/')
        for (part in parts) {
            val normalized = HiTvCategory.normalize(part)
            if (normalized != HiTvCategory.GENERAL.key) return normalized
        }
        return HiTvCategory.normalize(groupTitle)
    }

    private fun resolveCountry(
        defaultCountry: String?,
        tvgCountry: String,
        tvgId: String,
        groupTitle: String,
    ): String {
        if (!defaultCountry.isNullOrBlank()) return defaultCountry
        if (tvgCountry.isNotBlank()) {
            val firstCode = tvgCountry.split(';', ',').first().trim()
            val mapped = isoToCountryName(firstCode)
            if (mapped != null) return mapped
            return firstCode
        }
        if (tvgId.isNotBlank()) {
            val isoMatch = tvgIdCountryRegex.find(tvgId)
            if (isoMatch != null) {
                val mapped = isoToCountryName(isoMatch.groupValues[1])
                if (mapped != null) return mapped
            }
        }
        return inferCountryFromGroup(groupTitle)
    }

    private fun isoToCountryName(raw: String): String? = when (raw.trim().lowercase()) {
        "ma", "mar", "morocco", "maroc" -> "Morocco"
        "dz", "dza", "algeria" -> "Algeria"
        "tn", "tun", "tunisia" -> "Tunisia"
        "eg", "egy", "egypt" -> "Egypt"
        "fr", "fra", "france" -> "France"
        "de", "deu", "ger", "germany" -> "Germany"
        "es", "esp", "spain" -> "Spain"
        "it", "ita", "italy" -> "Italy"
        "gb", "uk", "gbr", "united kingdom" -> "UK"
        "us", "usa", "united states" -> "USA"
        "ca", "can", "canada" -> "Canada"
        "qa", "qat", "qatar" -> "Qatar"
        "sa", "sau", "ksa", "saudi arabia" -> "Saudi Arabia"
        "ae", "are", "uae" -> "UAE"
        "tr", "tur", "turkey" -> "Turkey"
        "jp", "jpn", "japan" -> "Japan"
        "in", "ind", "india" -> "India"
        "br", "bra", "brazil" -> "Brazil"
        "pt", "prt", "portugal" -> "Portugal"
        "nl", "nld", "netherlands" -> "Netherlands"
        "be", "bel", "belgium" -> "Belgium"
        "ch", "che", "switzerland" -> "Switzerland"
        "lb", "lbn", "lebanon" -> "Lebanon"
        "jo", "jor", "jordan" -> "Jordan"
        "kw", "kwt", "kuwait" -> "Kuwait"
        "ru", "rus", "russia" -> "Russia"
        "mx", "mex", "mexico" -> "Mexico"
        "ar", "arg", "argentina" -> "Argentina"
        "kr", "kor", "south korea" -> "South Korea"
        "cn", "chn", "china" -> "China"
        "au", "aus", "australia" -> "Australia"
        "int", "global" -> "International"
        else -> null
    }

    private fun inferCountryFromGroup(groupTitle: String): String {
        val lower = groupTitle.lowercase()
        return when {
            lower.contains("morocco") || lower.contains("maroc") || lower.contains("snrt") -> "Morocco"
            lower.contains("algeria") || lower.contains("algérie") -> "Algeria"
            lower.contains("tunisia") || lower.contains("tunisie") -> "Tunisia"
            lower.contains("egypt") || lower.contains("égypte") -> "Egypt"
            lower.contains("france") -> "France"
            lower.contains("germany") -> "Germany"
            lower.contains("spain") -> "Spain"
            lower.contains("italy") -> "Italy"
            lower.contains("uk") || lower.contains("britain") -> "UK"
            lower.contains("usa") || lower.contains("united states") -> "USA"
            lower.contains("canada") -> "Canada"
            lower.contains("qatar") -> "Qatar"
            lower.contains("saudi") -> "Saudi Arabia"
            lower.contains("uae") -> "UAE"
            lower.contains("turkey") -> "Turkey"
            lower.contains("japan") -> "Japan"
            lower.contains("india") -> "India"
            lower.contains("brazil") -> "Brazil"
            else -> "International"
        }
    }
}
