package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.enumClass.ThemeMode
import com.example.caixadafeirinha.domain.model.AppSettings
import com.example.caixadafeirinha.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository
) : ViewModel() {

    val state: StateFlow<AppSettings> = settings.appSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    fun onThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settings.setThemeMode(mode) }
    }

    fun onFontScale(scale: Float) {
        viewModelScope.launch { settings.setFontScale(scale) }
    }

    fun onPrivacyMode(enabled: Boolean) {
        viewModelScope.launch { settings.setPrivacyMode(enabled) }
    }
}