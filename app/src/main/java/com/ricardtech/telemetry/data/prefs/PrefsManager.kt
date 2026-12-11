package com.ricardtech.telemetry.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ricard_telemetry_prefs")

class PrefsManager(private val context: Context) {
    companion object {
        private val KEY_BASE_URL = stringPreferencesKey("base_url")
        private val KEY_SELECTED_APP_ID = stringPreferencesKey("selected_app_id")
        private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        const val DEFAULT_BASE_URL = "https://telemetry.ricardtech.top/"
    }

    val baseUrl: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_BASE_URL]?.takeIf { it.isNotBlank() } ?: DEFAULT_BASE_URL
    }

    val selectedAppId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_SELECTED_APP_ID] ?: ""
    }

    val darkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_DARK_MODE] ?: true
    }

    suspend fun setBaseUrl(url: String) {
        val normalized = url.trim().let { if (it.endsWith("/")) it else "$it/" }
        context.dataStore.edit { it[KEY_BASE_URL] = normalized }
    }

    suspend fun setSelectedAppId(appId: String) {
        context.dataStore.edit { it[KEY_SELECTED_APP_ID] = appId }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DARK_MODE] = enabled }
    }
}
