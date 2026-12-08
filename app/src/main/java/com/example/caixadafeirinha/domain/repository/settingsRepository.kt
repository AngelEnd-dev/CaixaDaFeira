package com.example.caixadafeirinha.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val selecteFeiraId: Flow<Long?>
    val onboardingDone: Flow<Boolean>
    suspend fun setSeletcedFeiraId(id: Long)
    suspend fun setOnboardingDone()
}