package com.example.caixadafeirinha.data.repository

import android.preference.PreferenceDataStore
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import com.example.caixadafeirinha.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
): SettingsRepository{
    private val keySelectedFeira = longPreferencesKey("selected_feira_id")
    private val keyOnboardingDone = booleanPreferencesKey("onborading_done")

    override val selecteFeiraId: Flow<Long?> =
        dataStore.data.map {it[keySelectedFeira] }

    override val onboardingDone: Flow<Boolean> =
        dataStore.data.map { it[keyOnboardingDone]?: false }

    override suspend fun setSeletcedFeiraId(id: Long) {
        dataStore.edit { it[keySelectedFeira] = id }
    }

    override suspend fun setOnboardingDone() {
        dataStore.edit { it[keyOnboardingDone] = true }
    }


}
