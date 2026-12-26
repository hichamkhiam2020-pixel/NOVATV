package com.example.data.model

import androidx.compose.runtime.Immutable

enum class StreamType(val wireValue: String) {
    HLS("hls"),
    YOUTUBE("youtube"),
    WEB("web");

    companion object {
        fun fromWire(raw: String?): StreamType = when (raw?.trim()?.lowercase()) {
            "youtube", "yt" -> YOUTUBE
            "web", "webview", "page" -> WEB
            else -> HLS
        }
    }
}

enum class StreamStatus(val wireValue: String) {
    VERIFIED_LIVE("VERIFIED_LIVE"),
    NOT_CONFIGURED("NOT_CONFIGURED"),
    AUTH_REQUIRED("AUTH_REQUIRED"),
    UNAVAILABLE("UNAVAILABLE");

    companion object {
        fun fromWire(raw: String?): StreamStatus = when (raw?.trim()?.uppercase()) {
            "VERIFIED_LIVE" -> VERIFIED_LIVE
            "AUTH_REQUIRED" -> AUTH_REQUIRED
            "UNAVAILABLE" -> UNAVAILABLE
            else -> NOT_CONFIGURED
        }
    }
}

enum class HiTvCategory(val key: String) {
    SPORTS("Sports"),
    NEWS("News"),
    MOVIES("Movies"),
    DOCUMENTARY("Documentary"),
    ENTERTAINMENT("Entertainment"),
    KIDS("Kids"),
    MUSIC("Music"),
    CULTURE("Culture"),
    GENERAL("General");

    companion object {
        fun normalize(raw: String?): String {
            val cleaned = raw?.trim()?.lowercase().orEmpty()
            return when {
                cleaned.contains("sport") || cleaned.contains("رياض") -> SPORTS.key
                cleaned.contains("news") || cleaned.contains("أخبار") || cleaned.contains("info") -> NEWS.key
                cleaned.contains("movie") || cleaned.contains("film") || cleaned.contains("cinema") || cleaned.contains("أفلام") -> MOVIES.key
                cleaned.contains("doc") || cleaned.contains("وثائق") -> DOCUMENTARY.key
                cleaned.contains("entertain") || cleaned.contains("ترفيه") || cleaned.contains("divert") -> ENTERTAINMENT.key
                cleaned.contains("kid") || cleaned.contains("child") || cleaned.contains("أطفال") || cleaned.contains("enfant") -> KIDS.key
                cleaned.contains("music") || cleaned.contains("موسيق") || cleaned.contains("musique") -> MUSIC.key
                cleaned.contains("cult") || cleaned.contains("ثقاف") || cleaned.contains("quran") || cleaned.contains("relig") -> CULTURE.key
                else -> GENERAL.key
            }
        }

        val ordered: List<HiTvCategory> = listOf(
            SPORTS, NEWS, MOVIES, DOCUMENTARY, ENTERTAINMENT, KIDS, MUSIC, CULTURE
        )
    }
}

@Immutable
data class ChannelItem(
    val id: String,
    val name: String,
    val logo: String,
    val country: String,
    val category: String,
    val streamType: String,
    val url: String,
    val enabled: Boolean,
    val isFavorite: Boolean,
    val broadcasterGroup: String = "GENERAL",
    val isPopular: Boolean = false,
    val isPaidAuthRequired: Boolean = false,
    val streamStatus: String = StreamStatus.NOT_CONFIGURED.wireValue,
) {
    val parsedStreamType: StreamType
        get() = StreamType.fromWire(streamType)

    val parsedStatus: StreamStatus
        get() = StreamStatus.fromWire(streamStatus)

    val isSnrt: Boolean
        get() = broadcasterGroup.equals("SNRT", ignoreCase = true)

    val hasStreamUrl: Boolean
        get() = url.isNotBlank()
}

@Immutable
data class MovieItem(
    val id: String,
    val title: String,
    val titleAr: String,
    val posterUrl: String,
    val genre: String,
    val region: String,
    val year: Int,
    val durationMin: Int,
    val rating: String,
    val synopsisAr: String,
    val synopsisFr: String,
    val streamUrl: String,
    val streamType: String = "hls",
    val isFeatured: Boolean = false,
    val isTestPreview: Boolean = false,
) {
    val hasStreamUrl: Boolean
        get() = streamUrl.isNotBlank()
}

@Immutable
data class RecentlyWatchedItem(
    val id: String,
    val name: String,
    val logo: String,
    val category: String,
    val streamType: String,
    val url: String,
    val isMovie: Boolean,
    val watchedAt: Long,
)

@Immutable
data class CountrySummary(
    val country: String,
    val channelCount: Int,
)

sealed interface SyncState {
    data object Idle : SyncState
    data object Refreshing : SyncState
    data class Success(val count: Int, val fromRemote: Boolean) : SyncState
    data class Error(val message: String) : SyncState
}

enum class AppLanguage(val code: String, val label: String, val isRtl: Boolean) {
    ARABIC("ar", "العربية", true),
    FRENCH("fr", "Français", false);

    companion object {
        fun fromCode(code: String?): AppLanguage = when (code?.lowercase()) {
            "fr" -> FRENCH
            else -> ARABIC
        }
    }
}
