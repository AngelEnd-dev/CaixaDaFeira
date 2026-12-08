package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.model.AppSettings
import com.example.caixadafeirinha.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    settings: SettingsRepository
) : ViewModel() {

    val showWelcome: StateFlow<Boolean?> = settings.onboardingDone
        .map<Boolean, Boolean?> { done -> !done }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val settings: StateFlow<AppSettings> = settings.appSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())
}