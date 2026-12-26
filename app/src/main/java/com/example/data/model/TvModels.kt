package com.example.data.model

enum class ChannelCategory(val key: String) {
    ALL("all"),
    SPORTS("sports"),
    NEWS("news"),
    MOVIES("movies"),
    ENTERTAINMENT("entertainment"),
    KIDS("kids"),
    DOCUMENTARY("documentary"),
    MUSIC("music"),
    GENERAL("general"),
    LOCAL("local");

    companion object {
        fun fromGroupTitle(raw: String): ChannelCategory {
            val g = raw.lowercase()
            return when {
                g.contains("sport") || g.contains("foot") || g.contains("رياض") -> SPORTS
                g.contains("news") || g.contains("info") || g.contains("business") || g.contains("weather") || g.contains("أخبار") || g.contains("اخبار") -> NEWS
                g.contains("movie") || g.contains("film") || g.contains("cinema") || g.contains("series") || g.contains("أفلام") || g.contains("افلام") -> MOVIES
                g.contains("kid") || g.contains("child") || g.contains("animation") || g.contains("family") || g.contains("cartoon") || g.contains("أطفال") -> KIDS
                g.contains("doc") || g.contains("science") || g.contains("nature") || g.contains("history") || g.contains("education") || g.contains("relig") || g.contains("quran") || g.contains("cultur") || g.contains("ثقاف") || g.contains("سادس") -> DOCUMENTARY
                g.contains("music") || g.contains("radio") || g.contains("موسيق") -> MUSIC
                g.contains("entertain") || g.contains("comedy") || g.contains("lifestyle") -> ENTERTAINMENT
                g.contains("local") || g.contains("regional") || g.contains("public") || g.contains("legislative") || g.contains("جهوي") -> LOCAL
                else -> GENERAL
            }
        }

        fun fromKey(key: String?): ChannelCategory =
            entries.firstOrNull { it.key == key } ?: ALL
    }
}

enum class SportsSubCategory(val key: String) {
    ALL("all"),
    FOOTBALL("football"),
    BASKETBALL("basketball"),
    TENNIS("tennis"),
    MOTORSPORT("motorsport"),
    COMBAT("combat"),
    ATHLETICS("athletics"),
    OTHER("other");

    companion object {
        fun classify(name: String, rawGroup: String): SportsSubCategory {
            val s = "$name $rawGroup".lowercase()
            return when {
                s.contains("foot") || s.contains("soccer") || s.contains("fifa") || s.contains("uefa") ||
                    s.contains("laliga") || s.contains("liga") || s.contains("premier") || s.contains("calcio") ||
                    s.contains("futbol") || s.contains("fútbol") || s.contains("كرة القدم") || s.contains("futebol") -> FOOTBALL
                s.contains("basket") || s.contains("nba") || s.contains("euroleague") || s.contains("hoops") -> BASKETBALL
                s.contains("tennis") || s.contains("atp") || s.contains("wta") || s.contains("padel") -> TENNIS
                s.contains("motor") || s.contains("f1") || s.contains("formula") || s.contains("racing") ||
                    s.contains("rally") || s.contains("moto") || s.contains("nascar") || s.contains("drift") -> MOTORSPORT
                s.contains("box") || s.contains("ufc") || s.contains("mma") || s.contains("fight") ||
                    s.contains("combat") || s.contains("wrestl") || s.contains("wwe") || s.contains("judo") || s.contains("karate") -> COMBAT
                s.contains("athlet") || s.contains("track") || s.contains("olymp") || s.contains("run") || s.contains("marathon") || s.contains("swim") -> ATHLETICS
                else -> OTHER
            }
        }

        fun fromKey(key: String?): SportsSubCategory =
            entries.firstOrNull { it.key == key } ?: ALL
    }
}

enum class ArabicSubCategory(val key: String) {
    ALL("all"),
    NEWS("news"),
    ENTERTAINMENT("entertainment"),
    MOVIES("movies"),
    KIDS("kids"),
    DOCUMENTARY("documentary"),
    CULTURE("culture"),
    RELIGIOUS("religious"),
    SPORTS("sports");

    companion object {
        fun classify(name: String, rawGroup: String, category: ChannelCategory): ArabicSubCategory {
            val s = "$name $rawGroup".lowercase()
            return when {
                s.contains("quran") || s.contains("qur'an") || s.contains("islam") || s.contains("relig") ||
                    s.contains("sunna") || s.contains("mecca") || s.contains("makkah") || s.contains("madina") ||
                    s.contains("قرآن") || s.contains("قران") || s.contains("السنة") || s.contains("السادسة") || s.contains("assadissa") -> RELIGIOUS
                s.contains("cultur") || s.contains("thakaf") || s.contains("thaqaf") || s.contains("tamazight") ||
                    s.contains("ثقاف") || s.contains("تراث") -> CULTURE
                category == ChannelCategory.SPORTS -> SPORTS
                category == ChannelCategory.NEWS -> NEWS
                category == ChannelCategory.MOVIES -> MOVIES
                category == ChannelCategory.KIDS -> KIDS
                category == ChannelCategory.DOCUMENTARY -> DOCUMENTARY
                else -> ENTERTAINMENT
            }
        }

        fun fromKey(key: String?): ArabicSubCategory =
            entries.firstOrNull { it.key == key } ?: ALL
    }
}

/**
 * Honest live stream status — never labels an untested, HTTP-200-only, VOD, or >=30m-delayed stream as VERIFIED_LIVE.
 */
enum class StreamAvailability {
    VERIFIED_LIVE,
    PLAYABLE_UNVERIFIED,
    OFFLINE,
    BROKEN_STREAM,
    SUBSCRIPTION_REQUIRED,
    REGION_RESTRICTED,
    NOT_AUTHORIZED,
    HTTP_BLOCKED;

    companion object {
        fun fromStored(value: String?): StreamAvailability = when (value) {
            "VERIFIED_LIVE", "LIVE" -> VERIFIED_LIVE
            "PLAYABLE_UNVERIFIED", "ONLINE", "UNKNOWN", "UNVERIFIED", null, "" -> PLAYABLE_UNVERIFIED
            "OFFLINE" -> OFFLINE
            "BROKEN_STREAM", "UNAVAILABLE" -> BROKEN_STREAM
            "SUBSCRIPTION_REQUIRED" -> SUBSCRIPTION_REQUIRED
            "REGION_RESTRICTED" -> REGION_RESTRICTED
            "NOT_AUTHORIZED" -> NOT_AUTHORIZED
            "HTTP_BLOCKED" -> HTTP_BLOCKED
            else -> PLAYABLE_UNVERIFIED
        }
    }

    val sortPriority: Int
        get() = when (this) {
            VERIFIED_LIVE -> 0
            PLAYABLE_UNVERIFIED -> 1
            REGION_RESTRICTED -> 2
            SUBSCRIPTION_REQUIRED -> 3
            NOT_AUTHORIZED -> 4
            HTTP_BLOCKED -> 5
            BROKEN_STREAM -> 6
            OFFLINE -> 7
        }
}

enum class AvailabilitySortOption {
    DEFAULT,
    AVAILABILITY,
    NAME,
}

data class CatalogStats(
    val totalDiscovered: Int = 0,
    val totalUnique: Int = 0,
    val totalArabic: Int = 0,
    val totalSports: Int = 0,
    val totalMorocco: Int = 0,
    val totalPlayable: Int = 0,
    val totalVerifiedLive: Int = 0,
    val totalUnavailable: Int = 0,
    val totalAuthorizedForRedistribution: Int = 0,
    val totalExternalAppRequired: Int = 0,
    val lastSyncMillis: Long = 0L,
    val lastMonitoredMillis: Long = 0L,
)

data class TvChannel(
    val id: String,
    val name: String,
    val logoUrl: String?,
    val streamUrl: String,
    val category: ChannelCategory,
    val rawGroupTitle: String,
    val countryCode: String,
    val countryName: String,
    val language: String,
    val isHttps: Boolean,
    val availability: StreamAvailability = when {
        streamUrl.isBlank() -> StreamAvailability.OFFLINE
        streamUrl.startsWith("https://", ignoreCase = true) -> StreamAvailability.PLAYABLE_UNVERIFIED
        else -> StreamAvailability.HTTP_BLOCKED
    },
    val nameArabic: String? = null,
    val streamQuality: String? = null,
    val isMorocco: Boolean = countryCode.equals("MA", ignoreCase = true),
    val isArabic: Boolean = language.equals("Arabic", ignoreCase = true),
    val isBeinMena: Boolean = false,
    val isOfficialBroadcaster: Boolean = false,
    val isAuthorizedForRedistribution: Boolean = false,
    val isVodOrDelayed: Boolean = false,
    val sportsSubCategory: String = SportsSubCategory.OTHER.key,
    val arabicSubCategory: String = ArabicSubCategory.ENTERTAINMENT.key,
    val rightsNote: String? = null,
    val officialWebUrl: String? = null,
    val officialAppPackage: String? = null,
    val sourceReferer: String? = null,
    val sourceUserAgent: String? = null,
    val lastCheckedMillis: Long = 0L,
    val liveProgramDateTimeMillis: Long? = null,
    val statusDetail: String? = null,
) {
    val hasPlayableUrl: Boolean
        get() = streamUrl.isNotBlank() &&
            isHttps &&
            availability != StreamAvailability.SUBSCRIPTION_REQUIRED &&
            availability != StreamAvailability.NOT_AUTHORIZED

    val requiresExternalApp: Boolean
        get() = !officialAppPackage.isNullOrBlank() && (!hasPlayableUrl || availability == StreamAvailability.SUBSCRIPTION_REQUIRED)
}

sealed class CatalogState {
    data object Loading : CatalogState()
    data class Success(
        val channels: List<TvChannel>,
        val lastUpdatedMillis: Long,
        val fromCache: Boolean,
        val warning: String? = null,
        val lastMonitoredMillis: Long = 0L,
        val stats: CatalogStats = CatalogStats(),
    ) : CatalogState()
    data class Error(
        val message: String,
        val cachedChannels: List<TvChannel> = emptyList(),
    ) : CatalogState()
}
