package com.example.data.network

import androidx.compose.runtime.Immutable

/**
 * Official public IPTV-org playlist sources requested for HI TV.
 *
 * Performance strategy:
 * - Morocco is synced automatically in the background ONLY when stale (>6h or never synced).
 * - France, Germany, and Spain are fetched lazily ONLY when the user opens those countries
 *   or taps Sync in Channel Manager.
 * - Global (index.m3u, 5,000+ channels) is NEVER downloaded on app startup; it is only
 *   fetched on explicit user action (or background refresh if already synced & >24h old).
 */
enum class IptvOrgSource(
    val key: String,
    val url: String,
    val defaultCountry: String?,
    val labelAr: String,
    val labelFr: String,
    val refreshIntervalMs: Long,
    val isHeavyGlobal: Boolean = false,
) {
    MOROCCO(
        key = "iptvorg_ma",
        url = "https://iptv-org.github.io/iptv/countries/ma.m3u",
        defaultCountry = "Morocco",
        labelAr = "المغرب (IPTV-org)",
        labelFr = "Maroc (IPTV-org)",
        refreshIntervalMs = 6L * 60L * 60L * 1000L, // 6 hours
    ),
    FRANCE(
        key = "iptvorg_fr",
        url = "https://iptv-org.github.io/iptv/countries/fr.m3u",
        defaultCountry = "France",
        labelAr = "فرنسا (IPTV-org)",
        labelFr = "France (IPTV-org)",
        refreshIntervalMs = 12L * 60L * 60L * 1000L, // 12 hours
    ),
    GERMANY(
        key = "iptvorg_de",
        url = "https://iptv-org.github.io/iptv/countries/de.m3u",
        defaultCountry = "Germany",
        labelAr = "ألمانيا (IPTV-org)",
        labelFr = "Allemagne (IPTV-org)",
        refreshIntervalMs = 12L * 60L * 60L * 1000L,
    ),
    SPAIN(
        key = "iptvorg_es",
        url = "https://iptv-org.github.io/iptv/countries/es.m3u",
        defaultCountry = "Spain",
        labelAr = "إسبانيا (IPTV-org)",
        labelFr = "Espagne (IPTV-org)",
        refreshIntervalMs = 12L * 60L * 60L * 1000L,
    ),
    GLOBAL(
        key = "iptvorg_global",
        url = "https://iptv-org.github.io/iptv/index.m3u",
        defaultCountry = null,
        labelAr = "العالمية (5,000+ قناة)",
        labelFr = "Mondial (5 000+ chaînes)",
        refreshIntervalMs = 24L * 60L * 60L * 1000L, // 24 hours
        isHeavyGlobal = true,
    );

    companion object {
        val priorityCountries: List<IptvOrgSource> = listOf(MOROCCO, FRANCE, GERMANY, SPAIN)

        fun forCountry(country: String?): IptvOrgSource? = when (country?.trim()?.lowercase()) {
            "morocco", "maroc", "ma", "المغرب" -> MOROCCO
            "france", "fr", "فرنسا" -> FRANCE
            "germany", "allemagne", "de", "ألمانيا" -> GERMANY
            "spain", "espagne", "es", "إسبانيا" -> SPAIN
            else -> null
        }

        fun fromKey(key: String): IptvOrgSource? = entries.firstOrNull { it.key == key }
    }
}

@Immutable
data class PlaylistSourceStatus(
    val source: IptvOrgSource,
    val lastSyncMillis: Long = 0L,
    val etag: String = "",
    val channelCount: Int = 0,
    val isSyncing: Boolean = false,
    val lastError: String? = null,
) {
    fun isStale(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (lastSyncMillis <= 0L) return true
        return (nowMillis - lastSyncMillis) >= source.refreshIntervalMs
    }
}
