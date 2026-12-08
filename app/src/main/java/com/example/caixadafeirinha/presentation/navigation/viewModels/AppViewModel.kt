package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.model.AppSettings
import com.example.caixadafeirinha.domain.repository.FeiraRepository
import com.example.caixadafeirinha.domain.repository.SettingsRepository
import com.example.caixadafeirinha.domain.useCase.ObserveCurrentFeiraIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    settings: SettingsRepository,
    feiras: FeiraRepository,
    currentFeiraId: ObserveCurrentFeiraIdUseCase
) : ViewModel() {

    val showWelcome: StateFlow<Boolean?> = settings.onboardingDone
        .map<Boolean, Boolean?> { done -> !done }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val settings: StateFlow<AppSettings> = settings.appSettings
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    /** Nome da feira selecionada, mostrado no topo do menu lateral. */
    val currentFeiraName: StateFlow<String?> =
        combine(feiras.observeAll(), currentFeiraId()) { list, id ->
            list.firstOrNull { it.id == id }?.name
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}