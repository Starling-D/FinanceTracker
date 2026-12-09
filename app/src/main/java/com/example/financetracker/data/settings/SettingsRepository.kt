package com.example.financetracker.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Top-level property so it's a singleton across the app
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val CURRENCY = stringPreferencesKey("currency")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
    }

    // Catch IOExceptions so the app doesn't crash if the DataStore file is corrupted
    private val dataStoreData = context.dataStore.data.catch { exception ->
        if (exception is IOException) {
            emit(androidx.datastore.preferences.core.emptyPreferences())
        } else {
            throw exception
        }
    }

    val darkTheme: Flow<Boolean> = dataStoreData.map { prefs ->
        prefs[Keys.DARK_THEME] ?: false // Default to light mode
    }

    val currency: Flow<String> = dataStoreData.map { prefs ->
        prefs[Keys.CURRENCY] ?: "$" // Default to Dollar
    }

    val notificationsEnabled: Flow<Boolean> = dataStoreData.map { prefs ->
        prefs[Keys.NOTIFICATIONS] ?: true // Default to enabled
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setCurrency(symbol: String) {
        context.dataStore.edit { it[Keys.CURRENCY] = symbol }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }
}