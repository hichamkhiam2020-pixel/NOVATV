package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.network.IptvOrgSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.hiTvDataStore: DataStore<Preferences> by preferencesDataStore(name = "hitv_prefs")

data class SourceSyncMeta(
    val lastSyncMillis: Long = 0L,
    val etag: String = "",
    val channelCount: Int = 0,
)

data class HiTvPrefs(
    val language: AppLanguage = AppLanguage.ARABIC,
    val remoteJsonUrl: String = "",
    val lastSyncMillis: Long = 0L,
    val lastSyncCount: Int = 0,
    val snrtIntegrationEnabled: Boolean = false,
    val snrtBackendProxyUrl: String = "",
    val sourceMeta: Map<String, SourceSyncMeta> = emptyMap(),
)

class HiTvPreferences(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val REMOTE_URL = stringPreferencesKey("remote_json_url")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
        val LAST_SYNC_COUNT = intPreferencesKey("last_sync_count")
        val SNRT_ENABLED = stringPreferencesKey("snrt_integration_enabled")
        val SNRT_BACKEND_URL = stringPreferencesKey("snrt_backend_proxy_url")

        fun sourceMillis(sourceKey: String) = longPreferencesKey("src_ts_$sourceKey")
        fun sourceEtag(sourceKey: String) = stringPreferencesKey("src_etag_$sourceKey")
        fun sourceCount(sourceKey: String) = intPreferencesKey("src_cnt_$sourceKey")
    }

    val prefsFlow: Flow<HiTvPrefs> = context.hiTvDataStore.data.map { prefs ->
        val meta = buildMap {
            for (src in IptvOrgSource.entries) {
                val ts = prefs[Keys.sourceMillis(src.key)] ?: 0L
                val etag = prefs[Keys.sourceEtag(src.key)].orEmpty()
                val cnt = prefs[Keys.sourceCount(src.key)] ?: 0
                put(src.key, SourceSyncMeta(lastSyncMillis = ts, etag = etag, channelCount = cnt))
            }
        }
        HiTvPrefs(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            remoteJsonUrl = prefs[Keys.REMOTE_URL].orEmpty(),
            lastSyncMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L,
            lastSyncCount = prefs[Keys.LAST_SYNC_COUNT] ?: 0,
            snrtIntegrationEnabled = prefs[Keys.SNRT_ENABLED] == "true",
            snrtBackendProxyUrl = prefs[Keys.SNRT_BACKEND_URL].orEmpty(),
            sourceMeta = meta,
        )
    }

    suspend fun currentPrefs(): HiTvPrefs = prefsFlow.first()

    suspend fun saveSnrtBackendConfig(enabled: Boolean, backendProxyUrl: String) {
        context.hiTvDataStore.edit {
            it[Keys.SNRT_ENABLED] = if (enabled) "true" else "false"
            it[Keys.SNRT_BACKEND_URL] = backendProxyUrl.trim()
        }
    }

    suspend fun getSourceMeta(source: IptvOrgSource): SourceSyncMeta {
        val prefs = currentPrefs()
        return prefs.sourceMeta[source.key] ?: SourceSyncMeta()
    }

    suspend fun saveSourceSyncMeta(
        source: IptvOrgSource,
        millis: Long,
        etag: String,
        channelCount: Int,
    ) {
        context.hiTvDataStore.edit {
            it[Keys.sourceMillis(source.key)] = millis
            it[Keys.sourceEtag(source.key)] = etag
            it[Keys.sourceCount(source.key)] = channelCount
            it[Keys.LAST_SYNC_MILLIS] = millis
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.hiTvDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setRemoteJsonUrl(url: String) {
        context.hiTvDataStore.edit { it[Keys.REMOTE_URL] = url.trim() }
    }

    suspend fun saveSyncMetadata(millis: Long, count: Int) {
        context.hiTvDataStore.edit {
            it[Keys.LAST_SYNC_MILLIS] = millis
            it[Keys.LAST_SYNC_COUNT] = count
        }
    }
}
