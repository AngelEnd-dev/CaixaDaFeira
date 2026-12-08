package com.example.caixadafeirinha.domain.repository

import com.example.caixadafeirinha.domain.enumClass.ThemeMode
import com.example.caixadafeirinha.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val selecteFeiraId: Flow<Long?>
    val onboardingDone: Flow<Boolean>
    val appSettings: Flow<AppSettings>
    suspend fun setSeletcedFeiraId(id: Long)
    suspend fun setOnboardingDone()
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setFontScale(scale: Float)
    suspend fun setPrivacyMode(enabled: Boolean)
}