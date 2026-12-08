package com.example.caixadafeirinha.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.caixadafeirinha.domain.enumClass.ThemeMode
import com.example.caixadafeirinha.domain.model.AppSettings
import com.example.caixadafeirinha.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
): SettingsRepository{
    private val keySelectedFeira = longPreferencesKey("selected_feira_id")
    private val keyOnboardingDone = booleanPreferencesKey("onborading_done")
    private val keyThemeMode = stringPreferencesKey("theme_mode")
    private val keyFontScale = floatPreferencesKey("font_scale")
    private val keyPrivacyMode = booleanPreferencesKey("privacy_mode")

    override val selecteFeiraId: Flow<Long?> =
        dataStore.data.map {it[keySelectedFeira] }

    override val onboardingDone: Flow<Boolean> =
        dataStore.data.map { it[keyOnboardingDone]?: false }

    override val appSettings: Flow<AppSettings> = dataStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[keyThemeMode]
                ?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
                ?: ThemeMode.DARK,
            fontScale = (prefs[keyFontScale] ?: 1f)
                .coerceIn(AppSettings.FONT_SCALE_MIN, AppSettings.FONT_SCALE_MAX),
            privacyMode = prefs[keyPrivacyMode] ?: false
        )
    }

    override suspend fun setSeletcedFeiraId(id: Long) {
        dataStore.edit { it[keySelectedFeira] = id }
    }

    override suspend fun setOnboardingDone() {
        dataStore.edit { it[keyOnboardingDone] = true }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[keyThemeMode] = mode.name }
    }

    override suspend fun setFontScale(scale: Float) {
        dataStore.edit {
            it[keyFontScale] = scale.coerceIn(AppSettings.FONT_SCALE_MIN, AppSettings.FONT_SCALE_MAX)
        }
    }

    override suspend fun setPrivacyMode(enabled: Boolean) {
        dataStore.edit { it[keyPrivacyMode] = enabled }
    }
}