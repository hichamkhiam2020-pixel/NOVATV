package com.example.data.network

import com.example.data.model.ArabicSubCategory
import com.example.data.model.ChannelCategory
import com.example.data.model.SportsSubCategory
import com.example.data.model.StreamAvailability
import com.example.data.model.TvChannel
import org.json.JSONArray
import java.util.Locale

data class ChannelMetadata(
    val countryCode: String,
    val language: String,
    val categoryRaw: String,
    val logoUrl: String?,
    val isNsfw: Boolean,
    val isArabic: Boolean,
)

/**
 * Parses official IPTV-org extended M3U playlists (global, Arabic, sports, Morocco)
 * including #EXTVLCOPT headers, and enriches entries from channels.json.
 * Never fabricates channel names, logos, countries, or stream URLs.
 * Never marks parsed streams as VERIFIED_LIVE before LiveStreamValidator verifies them.
 */
object M3uParser {

    private val attrRegex = Regex("""([a-zA-Z0-9_-]+)="([^"]*)"""")
    private val qualityRegex = Regex("""\b(4K|2160p|1080p|720p|540p|480p|360p|240p)\b""", RegexOption.IGNORE_CASE)

    private val arabicCountryCodes = setOf(
        "MA", "DZ", "TN", "LY", "EG", "SD", "MR",
        "SA", "AE", "QA", "KW", "BH", "OM", "YE",
        "IQ", "JO", "LB", "SY", "PS", "KM", "DJ", "SO",
    )

    fun parseChannelsJson(json: String): Map<String, ChannelMetadata> {
        val map = HashMap<String, ChannelMetadata>(16384)
        val arr = JSONArray(json)
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id", "").trim()
            if (id.isEmpty()) continue
            val country = obj.optString("country", "").trim().uppercase(Locale.US)
            val isNsfw = obj.optBoolean("is_nsfw", false)
            val langsArr = obj.optJSONArray("languages")
            var firstLangCode = ""
            var hasArabic = false
            if (langsArr != null) {
                for (j in 0 until langsArr.length()) {
                    val code = langsArr.optString(j, "").trim().lowercase(Locale.US)
                    if (j == 0) firstLangCode = code
                    if (code == "ara" || code == "ar") hasArabic = true
                }
            }
            val catsArr = obj.optJSONArray("categories")
            val firstCat = if (catsArr != null && catsArr.length() > 0) {
                catsArr.optString(0, "").trim()
            } else {
                ""
            }
            val logo = obj.optString("logo", "").trim().takeIf { it.startsWith("http") }
            map[id] = ChannelMetadata(
                countryCode = country,
                language = formatLanguageCode(firstLangCode),
                categoryRaw = firstCat,
                logoUrl = logo,
                isNsfw = isNsfw,
                isArabic = hasArabic || country in arabicCountryCodes,
            )
        }
        return map
    }

    fun parseM3u(
        content: String,
        metadataMap: Map<String, ChannelMetadata> = emptyMap(),
        maxChannels: Int = 12000,
        forceCountryCode: String? = null,
        forceCategory: ChannelCategory? = null,
        forceArabic: Boolean = false,
    ): List<TvChannel> {
        val channels = ArrayList<TvChannel>()
        val seenUrls = HashSet<String>()
        var currentMetaLine: String? = null
        var currentReferer: String? = null
        var currentUserAgent: String? = null

        for (rawLine in content.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            when {
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    currentMetaLine = line
                    currentReferer = null
                    currentUserAgent = null
                }
                line.startsWith("#EXTVLCOPT:http-referrer=", ignoreCase = true) -> {
                    currentReferer = line.substringAfter("=", "").trim().takeIf { it.startsWith("http") }
                }
                line.startsWith("#EXTVLCOPT:http-user-agent=", ignoreCase = true) -> {
                    currentUserAgent = line.substringAfter("=", "").trim().takeIf { it.isNotEmpty() }
                }
                !line.startsWith("#") && currentMetaLine != null -> {
                    val streamUrl = line
                    val metaLine = currentMetaLine
                    val referer = currentReferer
                    val userAgent = currentUserAgent
                    currentMetaLine = null
                    currentReferer = null
                    currentUserAgent = null

                    if (!streamUrl.startsWith("https://", ignoreCase = true) &&
                        !streamUrl.startsWith("http://", ignoreCase = true)
                    ) {
                        continue
                    }
                    val canonicalUrl = streamUrl.trimEnd('/')
                    if (!seenUrls.add(canonicalUrl)) continue

                    val channel = buildChannelFromExtInf(
                        extInf = metaLine,
                        streamUrl = streamUrl,
                        metadataMap = metadataMap,
                        forceCountryCode = forceCountryCode,
                        forceCategory = forceCategory,
                        forceArabic = forceArabic,
                        referer = referer,
                        userAgent = userAgent,
                    ) ?: continue
                    channels.add(channel)
                }
            }
        }

        return channels.take(maxChannels)
    }

    /**
     * Merges multiple IPTV-org discovery playlists (Morocco, Arabic, Sports, Global)
     * without duplicates while combining flags/metadata cleanly.
     */
    fun mergeUniquePlaylists(
        morocco: List<TvChannel>,
        arabic: List<TvChannel>,
        sports: List<TvChannel>,
        global: List<TvChannel>,
        maxUnique: Int = 12000,
    ): List<TvChannel> {
        val byUrl = LinkedHashMap<String, TvChannel>(12000)

        fun upsert(ch: TvChannel) {
            val key = ch.streamUrl.trimEnd('/').lowercase(Locale.US)
            if (key.isEmpty()) return
            val existing = byUrl[key]
            if (existing == null) {
                byUrl[key] = ch
            } else {
                val mergedCat = if (existing.category == ChannelCategory.GENERAL && ch.category != ChannelCategory.GENERAL) {
                    ch.category
                } else {
                    existing.category
                }
                val mergedArabic = existing.isArabic || ch.isArabic
                val mergedMorocco = existing.isMorocco || ch.isMorocco
                val mergedSportsSub = if (mergedCat == ChannelCategory.SPORTS) {
                    SportsSubCategory.classify(existing.name, "${existing.rawGroupTitle} ${ch.rawGroupTitle}").key
                } else {
                    existing.sportsSubCategory
                }
                val mergedArabicSub = if (mergedArabic) {
                    ArabicSubCategory.classify(existing.name, "${existing.rawGroupTitle} ${ch.rawGroupTitle}", mergedCat).key
                } else {
                    existing.arabicSubCategory
                }
                byUrl[key] = existing.copy(
                    logoUrl = existing.logoUrl ?: ch.logoUrl,
                    countryCode = existing.countryCode.ifBlank { ch.countryCode },
                    countryName = if (existing.countryName == "International" && ch.countryName != "International") ch.countryName else existing.countryName,
                    language = if (existing.language == "Other" && ch.language != "Other") ch.language else existing.language,
                    category = mergedCat,
                    isArabic = mergedArabic,
                    isMorocco = mergedMorocco,
                    sportsSubCategory = mergedSportsSub,
                    arabicSubCategory = mergedArabicSub,
                    streamQuality = existing.streamQuality ?: ch.streamQuality,
                    sourceReferer = existing.sourceReferer ?: ch.sourceReferer,
                    sourceUserAgent = existing.sourceUserAgent ?: ch.sourceUserAgent,
                )
            }
        }

        // Priority order: Morocco -> Arabic -> Sports -> Global
        morocco.forEach(::upsert)
        arabic.forEach(::upsert)
        sports.forEach(::upsert)
        global.forEach(::upsert)

        return byUrl.values
            .sortedWith(
                compareByDescending<TvChannel> { it.isMorocco }
                    .thenByDescending { it.isArabic }
                    .thenByDescending { it.category == ChannelCategory.SPORTS }
                    .thenByDescending { it.isHttps }
                    .thenByDescending { !it.logoUrl.isNullOrBlank() }
                    .thenBy { it.name.lowercase(Locale.US) }
            )
            .take(maxUnique)
    }

    private fun buildChannelFromExtInf(
        extInf: String,
        streamUrl: String,
        metadataMap: Map<String, ChannelMetadata>,
        forceCountryCode: String?,
        forceCategory: ChannelCategory?,
        forceArabic: Boolean,
        referer: String?,
        userAgent: String?,
    ): TvChannel? {
        val commaIdx = extInf.lastIndexOf(',')
        val displayName = if (commaIdx in 0 until extInf.lastIndex) {
            extInf.substring(commaIdx + 1).trim()
        } else {
            ""
        }
        val headerPart = if (commaIdx > 0) extInf.substring(0, commaIdx) else extInf
        val attrs = HashMap<String, String>()
        for (m in attrRegex.findAll(headerPart)) {
            attrs[m.groupValues[1].lowercase(Locale.US)] = m.groupValues[2].trim()
        }

        val tvgId = attrs["tvg-id"].orEmpty()
        val extra = metadataMap[tvgId]
        if (extra?.isNsfw == true) return null

        val name = displayName.ifBlank { attrs["tvg-name"].orEmpty() }.trim()
        if (name.isEmpty()) return null

        val rawGroup = attrs["group-title"].orEmpty().ifBlank { extra?.categoryRaw.orEmpty() }
        val gLow = rawGroup.lowercase(Locale.US)
        if (gLow.contains("xxx") || gLow.contains("adult") || gLow.contains("nsfw")) return null

        val rawLogo = attrs["tvg-logo"].orEmpty().takeIf { it.startsWith("http") }
            ?: extra?.logoUrl

        val countryCode = forceCountryCode?.uppercase(Locale.US)
            ?: attrs["tvg-country"].orEmpty().uppercase(Locale.US)
                .ifBlank { extra?.countryCode.orEmpty() }
                .ifBlank { inferCountryFromTvgId(tvgId) }

        val language = attrs["tvg-language"].orEmpty()
            .ifBlank { extra?.language.orEmpty() }
            .ifBlank { if (forceArabic) "Arabic" else inferLanguageFromCode(countryCode) }

        val isHttps = streamUrl.startsWith("https://", ignoreCase = true)
        val stableId = tvgId.ifBlank { "${name}_${streamUrl.hashCode()}" }
        val detectedQuality = qualityRegex.find(name)?.value?.let { q ->
            if (q.equals("4k", ignoreCase = true)) "4K" else q.lowercase(Locale.US)
        }
        val cleanName = name
            .replace(Regex("""\[Geo-blocked]""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\[Not 24/7]""", RegexOption.IGNORE_CASE), "")
            .trim()
        val isGeoHint = name.contains("geo-blocked", ignoreCase = true)
        val isMorocco = countryCode.equals("MA", ignoreCase = true)
        val isArabic = forceArabic ||
            extra?.isArabic == true ||
            language.equals("Arabic", ignoreCase = true) ||
            countryCode in arabicCountryCodes ||
            name.any { it in '\u0600'..'\u06FF' }

        val category = forceCategory ?: ChannelCategory.fromGroupTitle(rawGroup)
        val sportsSub = SportsSubCategory.classify(cleanName, rawGroup).key
        val arabicSub = ArabicSubCategory.classify(cleanName, rawGroup, category).key

        return TvChannel(
            id = "${stableId}_${streamUrl.hashCode()}",
            name = cleanName.ifBlank { name },
            logoUrl = rawLogo,
            streamUrl = streamUrl,
            category = category,
            rawGroupTitle = rawGroup.ifBlank { if (forceCategory == ChannelCategory.SPORTS) "Sports" else "General" },
            countryCode = countryCode,
            countryName = countryCodeToName(countryCode),
            language = language.ifBlank { "Other" },
            isHttps = isHttps,
            availability = when {
                !isHttps -> StreamAvailability.HTTP_BLOCKED
                else -> StreamAvailability.PLAYABLE_UNVERIFIED
            },
            streamQuality = detectedQuality,
            isMorocco = isMorocco,
            isArabic = isArabic,
            isAuthorizedForRedistribution = false, // Public discovery playlist does NOT grant redistribution rights
            sportsSubCategory = sportsSub,
            arabicSubCategory = arabicSub,
            rightsNote = "Public discovery link (redistribution rights unverified)",
            sourceReferer = referer,
            sourceUserAgent = userAgent,
            statusDetail = if (isGeoHint) "Broadcaster may restrict access by region" else null,
        )
    }

    private fun inferCountryFromTvgId(tvgId: String): String {
        val base = tvgId.substringBefore("@").trim()
        val dotIdx = base.lastIndexOf('.')
        if (dotIdx > 0 && base.length - dotIdx - 1 == 2) {
            val code = base.substring(dotIdx + 1).uppercase(Locale.US)
            if (code.all { it in 'A'..'Z' }) return code
        }
        return ""
    }

    fun countryCodeToName(code: String): String {
        if (code.length != 2) return if (code.isBlank()) "International" else code
        return runCatching {
            val loc = Locale("", code)
            loc.getDisplayCountry(Locale.ENGLISH).ifBlank { code }
        }.getOrDefault(code)
    }

    fun countryCodeToFlag(code: String): String {
        if (code.length != 2) return "🌍"
        val first = Character.codePointAt(code.uppercase(Locale.US), 0) - 0x41 + 0x1F1E6
        val second = Character.codePointAt(code.uppercase(Locale.US), 1) - 0x41 + 0x1F1E6
        return String(Character.toChars(first)) + String(Character.toChars(second))
    }

    private fun formatLanguageCode(code: String): String = when (code) {
        "ara", "ar" -> "Arabic"
        "tzm", "ber", "kab", "shi", "rif" -> "Amazigh"
        "fra", "fre" -> "French"
        "eng" -> "English"
        "spa" -> "Spanish"
        "deu", "ger" -> "German"
        "ita" -> "Italian"
        "por" -> "Portuguese"
        "tur" -> "Turkish"
        "rus" -> "Russian"
        "zho", "chi" -> "Chinese"
        "jpn" -> "Japanese"
        "kor" -> "Korean"
        "hin" -> "Hindi"
        "nld", "dut" -> "Dutch"
        "pol" -> "Polish"
        "swe" -> "Swedish"
        "ell", "gre" -> "Greek"
        "ind" -> "Indonesian"
        "fas", "per" -> "Persian"
        "heb" -> "Hebrew"
        else -> if (code.isNotBlank()) code.uppercase(Locale.US) else ""
    }

    private fun inferLanguageFromCode(countryCode: String): String = when (countryCode) {
        in arabicCountryCodes -> "Arabic"
        "FR", "BE", "CH", "CA", "SN", "CI", "CM" -> "French"
        "US", "GB", "AU", "NZ", "IE" -> "English"
        "ES", "MX", "AR", "CO", "CL", "PE" -> "Spanish"
        "DE", "AT" -> "German"
        "IT" -> "Italian"
        "PT", "BR" -> "Portuguese"
        "TR" -> "Turkish"
        else -> ""
    }
}
