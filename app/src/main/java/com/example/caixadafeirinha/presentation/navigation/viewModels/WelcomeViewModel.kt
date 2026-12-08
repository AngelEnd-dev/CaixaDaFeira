package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.model.Feira
import com.example.caixadafeirinha.domain.repository.FeiraRepository
import com.example.caixadafeirinha.domain.repository.SettingsRepository
import com.example.caixadafeirinha.domain.useCase.SaveFeiraUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val feiras: FeiraRepository,
    private val saveFeira: SaveFeiraUseCase,
    private val settings: SettingsRepository
) : ViewModel() {

    private val _done = Channel<Unit>(Channel.BUFFERED)
    val done: Flow<Unit> = _done.receiveAsFlow()


    fun onStart(feiraName: String) {
        viewModelScope.launch {
            if (feiras.observeAll().first().isEmpty()) {
                val name = feiraName.trim().ifBlank { "Minha feira" }
                saveFeira(Feira(name = name), select = true)
            }
            settings.setOnboardingDone()
            _done.trySend(Unit)
        }
    }
}