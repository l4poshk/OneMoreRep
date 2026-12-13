package com.onemorerep.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

enum class ThemeMode { SYSTEM, LIGHT, DARK }

// Everything saved in Settings. The defaults are used on the first start.
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 0,
)

interface SettingsRepository {
    fun observeSettings(): Flow<AppSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setReminderEnabled(enabled: Boolean)
    suspend fun setReminderTime(hour: Int, minute: Int)
}

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override fun observeSettings(): Flow<AppSettings> = dataStore.data.map { preferences ->
        val defaults = AppSettings()
        AppSettings(
            themeMode = ThemeMode.valueOf(preferences[THEME_KEY] ?: defaults.themeMode.name),
            reminderEnabled = preferences[REMINDER_ENABLED_KEY] ?: defaults.reminderEnabled,
            reminderHour = preferences[REMINDER_HOUR_KEY] ?: defaults.reminderHour,
            reminderMinute = preferences[REMINDER_MINUTE_KEY] ?: defaults.reminderMinute,
        )
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences -> preferences[THEME_KEY] = mode.name }
    }

    override suspend fun setReminderEnabled(enabled: Boolean) {
        dataStore.edit { preferences -> preferences[REMINDER_ENABLED_KEY] = enabled }
    }

    override suspend fun setReminderTime(hour: Int, minute: Int) {
        dataStore.edit { preferences ->
            preferences[REMINDER_HOUR_KEY] = hour
            preferences[REMINDER_MINUTE_KEY] = minute
        }
    }

    private companion object {
        val THEME_KEY = stringPreferencesKey("theme_mode")
        val REMINDER_ENABLED_KEY = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR_KEY = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE_KEY = intPreferencesKey("reminder_minute")
    }
}
