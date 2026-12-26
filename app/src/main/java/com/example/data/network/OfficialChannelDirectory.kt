package com.example.data.network

import com.example.data.model.ArabicSubCategory
import com.example.data.model.ChannelCategory
import com.example.data.model.SportsSubCategory
import com.example.data.model.StreamAvailability
import com.example.data.model.TvChannel

/**
 * Official verified metadata for Moroccan national/private broadcasters and
 * beIN SPORTS MENA services.
 *
 * - Contains NO invented or pirated M3U8 stream URLs.
 * - Live stream URLs come strictly from dynamic IPTV-org playlist discovery
 *   (index.m3u, languages/ara.m3u, categories/sports.m3u, countries/ma.m3u).
 * - Public M3U discovery links are NEVER falsely marked authorized for redistribution.
 * - Premium channels point explicitly to official websites or Google Play apps.
 */
data class OfficialChannelTemplate(
    val id: String,
    val matchKeys: List<String>,
    val name: String,
    val nameArabic: String,
    val category: ChannelCategory,
    val countryCode: String,
    val countryName: String,
    val language: String,
    val officialWebUrl: String,
    val officialAppPackage: String? = null,
    val isMorocco: Boolean = false,
    val isArabic: Boolean = true,
    val isBeinMena: Boolean = false,
    val requiresSubscription: Boolean = false,
    val defaultStatusNote: String? = null,
)

object OfficialChannelDirectory {

    const val SNRT_LIVE_URL = "https://snrtlive.ma/"
    const val SNRT_APP_PACKAGE = "ma.snrt.live"
    const val BEIN_HOME_AR_URL = "https://www.bein.com/ar/"
    const val BEIN_SPORTS_AR_URL = "https://www.beinsports.com/ar/"
    const val BEIN_APP_PACKAGE = "ptv.bein.mena"

    val moroccoTemplates: List<OfficialChannelTemplate> = listOf(
        OfficialChannelTemplate(
            id = "official_ma_al_aoula",
            matchKeys = listOf("al aoula", "alaoula", "aoula", "الأولى"),
            name = "Al Aoula",
            nameArabic = "الأولى",
            category = ChannelCategory.GENERAL,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Arabic",
            officialWebUrl = SNRT_LIVE_URL,
            officialAppPackage = SNRT_APP_PACKAGE,
            isMorocco = true,
        ),
        OfficialChannelTemplate(
            id = "official_ma_arryadia",
            matchKeys = listOf("arryadia", "arriyadia", "al riyadia", "الرياضية"),
            name = "Arryadia",
            nameArabic = "الرياضية",
            category = ChannelCategory.SPORTS,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Arabic",
            officialWebUrl = SNRT_LIVE_URL,
            officialAppPackage = SNRT_APP_PACKAGE,
            isMorocco = true,
        ),
        OfficialChannelTemplate(
            id = "official_ma_arryadia_tnt",
            matchKeys = listOf("arryadia tnt", "arriyadia tnt", "arryadia 3", "الرياضية tnt"),
            name = "Arryadia TNT",
            nameArabic = "الرياضية TNT",
            category = ChannelCategory.SPORTS,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Arabic",
            officialWebUrl = SNRT_LIVE_URL,
            officialAppPackage = SNRT_APP_PACKAGE,
            isMorocco = true,
            defaultStatusNote = "Official broadcast via SNRT Live",
        ),
        OfficialChannelTemplate(
            id = "official_ma_al_maghribia",
            matchKeys = listOf("al maghribia", "almaghribia", "maghribia", "المغربية"),
            name = "Al Maghribia",
            nameArabic = "المغربية",
            category = ChannelCategory.GENERAL,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Arabic",
            officialWebUrl = SNRT_LIVE_URL,
            officialAppPackage = SNRT_APP_PACKAGE,
            isMorocco = true,
        ),
        OfficialChannelTemplate(
            id = "official_ma_tamazight",
            matchKeys = listOf("tamazight", "تمازيغت", "الرابعة"),
            name = "Tamazight TV",
            nameArabic = "تمازيغت",
            category = ChannelCategory.GENERAL,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Amazigh",
            officialWebUrl = SNRT_LIVE_URL,
            officialAppPackage = SNRT_APP_PACKAGE,
            isMorocco = true,
        ),
        OfficialChannelTemplate(
            id = "official_ma_laayoune",
            matchKeys = listOf("laayoune", "laâyoune", "العيون"),
            name = "Laayoune TV",
            nameArabic = "العيون",
            category = ChannelCategory.LOCAL,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Arabic",
            officialWebUrl = SNRT_LIVE_URL,
            officialAppPackage = SNRT_APP_PACKAGE,
            isMorocco = true,
        ),
        OfficialChannelTemplate(
            id = "official_ma_assadissa",
            matchKeys = listOf("assadissa", "asadissa", "السادسة"),
            name = "Assadissa",
            nameArabic = "السادسة",
            category = ChannelCategory.DOCUMENTARY,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Arabic",
            officialWebUrl = SNRT_LIVE_URL,
            officialAppPackage = SNRT_APP_PACKAGE,
            isMorocco = true,
        ),
        OfficialChannelTemplate(
            id = "official_ma_athaqafia",
            matchKeys = listOf("athaqafia", "arrabiaa", "arrabia", "الثقافية"),
            name = "Athaqafia",
            nameArabic = "الثقافية",
            category = ChannelCategory.DOCUMENTARY,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Arabic",
            officialWebUrl = SNRT_LIVE_URL,
            officialAppPackage = SNRT_APP_PACKAGE,
            isMorocco = true,
        ),
        OfficialChannelTemplate(
            id = "official_ma_aflam",
            matchKeys = listOf("aflam tv", "aflam", "أفلام tv", "افلام"),
            name = "Aflam TV",
            nameArabic = "أفلام TV",
            category = ChannelCategory.MOVIES,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Arabic",
            officialWebUrl = SNRT_LIVE_URL,
            officialAppPackage = SNRT_APP_PACKAGE,
            isMorocco = true,
            defaultStatusNote = "Official broadcast via SNRT Live",
        ),
        OfficialChannelTemplate(
            id = "official_ma_2m",
            matchKeys = listOf("2m monde", "2m tv", "2m national", "2m"),
            name = "2M",
            nameArabic = "دوزيم 2M",
            category = ChannelCategory.GENERAL,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Arabic",
            officialWebUrl = "https://2m.ma/",
            isMorocco = true,
        ),
        OfficialChannelTemplate(
            id = "official_ma_medi1_arabic",
            matchKeys = listOf("medi1 tv arabic", "medi 1 tv arabic", "medi1tv arabic", "medi 1 arabic", "medi1 news"),
            name = "Medi1 TV Arabic",
            nameArabic = "ميدي 1 تيفي العربية",
            category = ChannelCategory.NEWS,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Arabic",
            officialWebUrl = "https://www.medi1news.com/ar/en-direct",
            isMorocco = true,
        ),
        OfficialChannelTemplate(
            id = "official_ma_medi1_afrique",
            matchKeys = listOf("medi1 tv afrique", "medi 1 tv afrique", "medi1tv afrique", "medi1 afrique"),
            name = "Medi1 TV Afrique",
            nameArabic = "ميدي 1 تيفي إفريقيا",
            category = ChannelCategory.NEWS,
            countryCode = "MA",
            countryName = "Morocco",
            language = "French",
            officialWebUrl = "https://www.medi1tv.com/en/live",
            isMorocco = true,
            isArabic = false,
        ),
        OfficialChannelTemplate(
            id = "official_ma_medi1_tv",
            matchKeys = listOf("medi1 tv maghreb", "medi 1 tv maghreb", "medi1 tv", "medi 1 tv", "medi1tv"),
            name = "Medi1 TV",
            nameArabic = "ميدي 1 تيفي",
            category = ChannelCategory.NEWS,
            countryCode = "MA",
            countryName = "Morocco",
            language = "French",
            officialWebUrl = "https://www.medi1tv.com/en/live",
            isMorocco = true,
            isArabic = false,
        ),
        OfficialChannelTemplate(
            id = "official_ma_tele_maroc",
            matchKeys = listOf("tele maroc", "télé maroc", "telemaroc", "تيلي ماروك"),
            name = "Télé Maroc",
            nameArabic = "تيلي ماروك",
            category = ChannelCategory.GENERAL,
            countryCode = "MA",
            countryName = "Morocco",
            language = "Arabic",
            officialWebUrl = "https://www.telemaroc.tv/",
            isMorocco = true,
        ),
    )

    val beinMenaTemplates: List<OfficialChannelTemplate> = listOf(
        OfficialChannelTemplate(
            id = "official_bein_news",
            matchKeys = listOf("bein sports news", "bein sport news", "bein news"),
            name = "beIN SPORTS NEWS",
            nameArabic = "بين سبورت الإخبارية",
            category = ChannelCategory.SPORTS,
            countryCode = "QA",
            countryName = "Qatar (MENA)",
            language = "Arabic",
            officialWebUrl = BEIN_SPORTS_AR_URL,
            officialAppPackage = BEIN_APP_PACKAGE,
            isBeinMena = true,
            requiresSubscription = false,
            defaultStatusNote = "Free-to-air via official beIN platforms",
        ),
        OfficialChannelTemplate(
            id = "official_bein_fta",
            matchKeys = listOf("bein sports fta", "bein sports free", "bein sports open", "bein sports hd (fta)"),
            name = "beIN SPORTS (Free-to-Air)",
            nameArabic = "بين سبورت المفتوحة",
            category = ChannelCategory.SPORTS,
            countryCode = "QA",
            countryName = "Qatar (MENA)",
            language = "Arabic",
            officialWebUrl = BEIN_SPORTS_AR_URL,
            officialAppPackage = BEIN_APP_PACKAGE,
            isBeinMena = true,
            requiresSubscription = false,
            defaultStatusNote = "Official free-to-air broadcasts via beIN",
        ),
        OfficialChannelTemplate(
            id = "official_bein_connect",
            matchKeys = emptyList(),
            name = "beIN CONNECT MENA",
            nameArabic = "بي إن كونكت العربية",
            category = ChannelCategory.SPORTS,
            countryCode = "QA",
            countryName = "Qatar (MENA)",
            language = "Arabic",
            officialWebUrl = BEIN_HOME_AR_URL,
            officialAppPackage = BEIN_APP_PACKAGE,
            isBeinMena = true,
            requiresSubscription = true,
            defaultStatusNote = "Official streaming service — active subscription required",
        ),
        OfficialChannelTemplate(
            id = "official_bein_1",
            matchKeys = emptyList(),
            name = "beIN SPORTS 1 HD",
            nameArabic = "بين سبورت 1",
            category = ChannelCategory.SPORTS,
            countryCode = "QA",
            countryName = "Qatar (MENA)",
            language = "Arabic",
            officialWebUrl = BEIN_HOME_AR_URL,
            officialAppPackage = BEIN_APP_PACKAGE,
            isBeinMena = true,
            requiresSubscription = true,
            defaultStatusNote = "Encrypted pay-TV channel — open official beIN app",
        ),
        OfficialChannelTemplate(
            id = "official_bein_2",
            matchKeys = emptyList(),
            name = "beIN SPORTS 2 HD",
            nameArabic = "بين سبورت 2",
            category = ChannelCategory.SPORTS,
            countryCode = "QA",
            countryName = "Qatar (MENA)",
            language = "Arabic",
            officialWebUrl = BEIN_HOME_AR_URL,
            officialAppPackage = BEIN_APP_PACKAGE,
            isBeinMena = true,
            requiresSubscription = true,
            defaultStatusNote = "Encrypted pay-TV channel — open official beIN app",
        ),
        OfficialChannelTemplate(
            id = "official_bein_3",
            matchKeys = emptyList(),
            name = "beIN SPORTS 3 HD",
            nameArabic = "بين سبورت 3",
            category = ChannelCategory.SPORTS,
            countryCode = "QA",
            countryName = "Qatar (MENA)",
            language = "Arabic",
            officialWebUrl = BEIN_HOME_AR_URL,
            officialAppPackage = BEIN_APP_PACKAGE,
            isBeinMena = true,
            requiresSubscription = true,
            defaultStatusNote = "Encrypted pay-TV channel — open official beIN app",
        ),
    )

    private fun normalize(value: String): String =
        value.lowercase()
            .replace(Regex("""\([^)]*\)"""), " ")
            .replace(Regex("""\[[^\]]*]"""), " ")
            .replace(Regex("""\b(hd|sd|fhd|uhd|4k|1080p|720p|480p|geo-blocked|not 24/7)\b"""), " ")
            .replace(Regex("""[^a-z0-9\u0600-\u06FF]+"""), " ")
            .trim()

    fun matchMoroccoTemplate(channelName: String): OfficialChannelTemplate? {
        val norm = normalize(channelName)
        return moroccoTemplates
            .sortedByDescending { t -> t.matchKeys.maxOfOrNull { it.length } ?: 0 }
            .firstOrNull { tpl ->
                tpl.matchKeys.any { key ->
                    val nk = normalize(key)
                    norm == nk || norm.startsWith("$nk ") || norm.contains(" $nk ") || norm.endsWith(" $nk")
                }
            }
    }

    fun matchBeinTemplate(channelName: String): OfficialChannelTemplate? {
        val norm = normalize(channelName)
        if (!norm.contains("bein")) return null
        return beinMenaTemplates
            .filter { it.matchKeys.isNotEmpty() }
            .firstOrNull { tpl ->
                tpl.matchKeys.any { key ->
                    val nk = normalize(key)
                    norm == nk || norm.contains(nk)
                }
            }
    }

    fun mergeWithOfficialDirectory(discovered: List<TvChannel>): List<TvChannel> {
        val matchedMoroccoIds = HashSet<String>()
        val matchedBeinIds = HashSet<String>()

        val enriched = discovered.map { ch ->
            val maTpl = if (ch.countryCode.equals("MA", ignoreCase = true) || ch.isMorocco) {
                matchMoroccoTemplate(ch.name)
            } else {
                matchMoroccoTemplate(ch.name)?.takeIf { tpl ->
                    tpl.id != "official_ma_2m" && ch.countryCode.isBlank()
                }
            }

            if (maTpl != null) {
                matchedMoroccoIds.add(maTpl.id)
                val cat = if (ch.category == ChannelCategory.GENERAL) maTpl.category else ch.category
                return@map ch.copy(
                    nameArabic = ch.nameArabic ?: maTpl.nameArabic,
                    countryCode = "MA",
                    countryName = "Morocco",
                    category = cat,
                    isMorocco = true,
                    isArabic = ch.isArabic || maTpl.isArabic,
                    isOfficialBroadcaster = true,
                    sportsSubCategory = if (cat == ChannelCategory.SPORTS) SportsSubCategory.FOOTBALL.key else ch.sportsSubCategory,
                    arabicSubCategory = ArabicSubCategory.classify(maTpl.name, ch.rawGroupTitle, cat).key,
                    officialWebUrl = ch.officialWebUrl ?: maTpl.officialWebUrl,
                    officialAppPackage = ch.officialAppPackage ?: maTpl.officialAppPackage,
                    sourceReferer = ch.sourceReferer ?: if (maTpl.officialWebUrl == SNRT_LIVE_URL) SNRT_LIVE_URL else null,
                )
            }

            val beinTpl = matchBeinTemplate(ch.name)
            if (beinTpl != null) {
                matchedBeinIds.add(beinTpl.id)
                return@map ch.copy(
                    nameArabic = ch.nameArabic ?: beinTpl.nameArabic,
                    category = ChannelCategory.SPORTS,
                    isArabic = true,
                    isBeinMena = true,
                    isOfficialBroadcaster = true,
                    sportsSubCategory = SportsSubCategory.FOOTBALL.key,
                    arabicSubCategory = ArabicSubCategory.SPORTS.key,
                    officialWebUrl = ch.officialWebUrl ?: beinTpl.officialWebUrl,
                    officialAppPackage = ch.officialAppPackage ?: beinTpl.officialAppPackage,
                )
            }

            if (ch.name.contains("bein", ignoreCase = true) && !ch.name.contains("news", ignoreCase = true)) {
                // Never expose unauthorized premium beIN SPORTS links; route to official app
                ch.copy(
                    streamUrl = "",
                    isBeinMena = true,
                    isArabic = ch.isArabic || ch.language.equals("Arabic", ignoreCase = true),
                    availability = StreamAvailability.SUBSCRIPTION_REQUIRED,
                    isAuthorizedForRedistribution = false,
                    officialWebUrl = BEIN_HOME_AR_URL,
                    officialAppPackage = BEIN_APP_PACKAGE,
                    rightsNote = "Premium pay-TV channel — requires official beIN subscription",
                    statusDetail = "Redirected to official beIN app/website",
                )
            } else {
                ch
            }
        }

        val fallbackEntries = ArrayList<TvChannel>()
        moroccoTemplates.forEach { tpl ->
            if (tpl.id !in matchedMoroccoIds) fallbackEntries.add(tpl.toPortalOnlyChannel())
        }
        beinMenaTemplates.forEach { tpl ->
            if (tpl.id !in matchedBeinIds) fallbackEntries.add(tpl.toPortalOnlyChannel())
        }

        return enriched + fallbackEntries
    }

    private fun OfficialChannelTemplate.toPortalOnlyChannel(): TvChannel = TvChannel(
        id = id,
        name = name,
        nameArabic = nameArabic,
        logoUrl = null,
        streamUrl = "",
        category = category,
        rawGroupTitle = if (isBeinMena) "beIN SPORTS MENA" else "Morocco Official",
        countryCode = countryCode,
        countryName = countryName,
        language = language,
        isHttps = true,
        availability = if (requiresSubscription) {
            StreamAvailability.SUBSCRIPTION_REQUIRED
        } else {
            StreamAvailability.OFFLINE
        },
        isMorocco = isMorocco,
        isArabic = isArabic,
        isBeinMena = isBeinMena,
        isOfficialBroadcaster = true,
        isAuthorizedForRedistribution = false,
        sportsSubCategory = if (category == ChannelCategory.SPORTS) SportsSubCategory.FOOTBALL.key else SportsSubCategory.OTHER.key,
        arabicSubCategory = ArabicSubCategory.classify(name, nameArabic, category).key,
        rightsNote = if (requiresSubscription) "Subscription required — official broadcaster app only" else "Watch via official broadcaster portal",
        officialWebUrl = officialWebUrl,
        officialAppPackage = officialAppPackage,
        statusDetail = defaultStatusNote,
    )
}
