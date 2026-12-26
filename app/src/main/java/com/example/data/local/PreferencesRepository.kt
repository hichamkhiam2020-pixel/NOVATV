package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.novaDataStore: DataStore<Preferences> by preferencesDataStore(name = "novatv_prefs")

enum class AppLanguage(val code: String, val nativeLabel: String, val isRtl: Boolean) {
    ARABIC("ar", "العربية", true),
    FRENCH("fr", "Français", false),
    ENGLISH("en", "English", false);

    companion object {
        fun fromCode(code: String?): AppLanguage = when (code?.lowercase()) {
            "ar" -> ARABIC
            "fr" -> FRENCH
            else -> ENGLISH
        }
    }
}

data class NovaPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val showHttpsOnly: Boolean = true,
    val lastCatalogSyncMillis: Long = 0L,
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val HTTPS_ONLY = booleanPreferencesKey("show_https_only")
        val LAST_SYNC = longPreferencesKey("last_catalog_sync_ms")
    }

    val preferences: Flow<NovaPreferences> = context.novaDataStore.data.map { prefs ->
        val defaultLang = when (Locale.getDefault().language.lowercase()) {
            "ar" -> "ar"
            "fr" -> "fr"
            else -> "en"
        }
        NovaPreferences(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: defaultLang),
            showHttpsOnly = prefs[Keys.HTTPS_ONLY] ?: true,
            lastCatalogSyncMillis = prefs[Keys.LAST_SYNC] ?: 0L,
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.novaDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setShowHttpsOnly(httpsOnly: Boolean) {
        context.novaDataStore.edit { it[Keys.HTTPS_ONLY] = httpsOnly }
    }

    suspend fun setLastCatalogSync(epochMillis: Long) {
        context.novaDataStore.edit { it[Keys.LAST_SYNC] = epochMillis }
    }
}
