package com.thecourt.game.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsStore by preferencesDataStore(name = "court_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val music = booleanPreferencesKey("music")
        val sound = booleanPreferencesKey("sound")
        val brightness = floatPreferencesKey("brightness")
        val graphics = stringPreferencesKey("graphics")
        val accessibility = booleanPreferencesKey("accessibility")
        val notifications = booleanPreferencesKey("notifications")
        val darkMode = booleanPreferencesKey("dark_mode")
        val materialYou = booleanPreferencesKey("material_you")
    }

    val settings: Flow<GameSettings> = context.settingsStore.data.map { prefs ->
        GameSettings(
            musicEnabled = prefs[Keys.music] ?: true,
            soundEnabled = prefs[Keys.sound] ?: true,
            brightness = prefs[Keys.brightness] ?: 0.75f,
            graphics = prefs[Keys.graphics] ?: "متوازن",
            accessibility = prefs[Keys.accessibility] ?: false,
            notifications = prefs[Keys.notifications] ?: false,
            darkMode = prefs[Keys.darkMode] ?: true,
            materialYou = prefs[Keys.materialYou] ?: true
        )
    }

    suspend fun setMusic(enabled: Boolean) = context.settingsStore.edit { it[Keys.music] = enabled }
    suspend fun setSound(enabled: Boolean) = context.settingsStore.edit { it[Keys.sound] = enabled }
    suspend fun setBrightness(value: Float) = context.settingsStore.edit { it[Keys.brightness] = value.coerceIn(0.25f, 1f) }
    suspend fun setGraphics(value: String) = context.settingsStore.edit { it[Keys.graphics] = value }
    suspend fun setAccessibility(enabled: Boolean) = context.settingsStore.edit { it[Keys.accessibility] = enabled }
    suspend fun setNotifications(enabled: Boolean) = context.settingsStore.edit { it[Keys.notifications] = enabled }
    suspend fun setDarkMode(enabled: Boolean) = context.settingsStore.edit { it[Keys.darkMode] = enabled }
    suspend fun setMaterialYou(enabled: Boolean) = context.settingsStore.edit { it[Keys.materialYou] = enabled }
}
