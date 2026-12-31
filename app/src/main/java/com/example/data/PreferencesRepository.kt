package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mathSproutPrefs by preferencesDataStore(name = "mathsprout_prefs")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class AppSettings(
    val activeKidId: String = "",
    val hapticsEnabled: Boolean = true,
    val showHintsByDefault: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
)

class PreferencesRepository(private val context: Context) {
    private val activeKidKey = stringPreferencesKey("active_kid_id")
    private val hapticsKey = booleanPreferencesKey("haptics_enabled")
    private val hintsKey = booleanPreferencesKey("show_hints_default")
    private val themeModeKey = stringPreferencesKey("theme_mode")

    val settingsFlow: Flow<AppSettings> = context.applicationContext.mathSproutPrefs.data.map { prefs ->
        val rawTheme = prefs[themeModeKey] ?: ThemeMode.SYSTEM.name
        AppSettings(
            activeKidId = prefs[activeKidKey] ?: "",
            hapticsEnabled = prefs[hapticsKey] ?: true,
            showHintsByDefault = prefs[hintsKey] ?: false,
            themeMode = ThemeMode.entries.firstOrNull { it.name == rawTheme } ?: ThemeMode.SYSTEM
        )
    }

    suspend fun setActiveKidId(kidId: String) {
        context.applicationContext.mathSproutPrefs.edit { it[activeKidKey] = kidId }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.applicationContext.mathSproutPrefs.edit { it[hapticsKey] = enabled }
    }

    suspend fun setShowHintsByDefault(enabled: Boolean) {
        context.applicationContext.mathSproutPrefs.edit { it[hintsKey] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.applicationContext.mathSproutPrefs.edit { it[themeModeKey] = mode.name }
    }
}
