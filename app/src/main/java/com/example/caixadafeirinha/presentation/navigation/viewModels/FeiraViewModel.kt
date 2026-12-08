package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.model.Feira
import com.example.caixadafeirinha.domain.repository.FeiraRepository
import com.example.caixadafeirinha.domain.repository.SettingsRepository
import com.example.caixadafeirinha.domain.useCase.DeleteFeiraUseCase
import com.example.caixadafeirinha.domain.useCase.ObserveCurrentFeiraIdUseCase
import com.example.caixadafeirinha.domain.useCase.SaveFeiraUseCase
import com.example.caixadafeirinha.presentation.state.FeirasUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeirasViewModel @Inject constructor(
    private val feiras: FeiraRepository,
    observeCurrentFeiraId: ObserveCurrentFeiraIdUseCase,
    private val settings: SettingsRepository,
    private val saveFeira: SaveFeiraUseCase,
    private val deleteFeira: DeleteFeiraUseCase
) : ViewModel() {

    val state: StateFlow<FeirasUiState> =
        combine(feiras.observeAll(), observeCurrentFeiraId()) { list, selected ->
            FeirasUiState(feiras = list, selectedId = selected)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FeirasUiState())

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    fun onSelect(id: Long) {
        viewModelScope.launch { settings.setSeletcedFeiraId(id) }
    }

    fun onCreate(name: String) {
        viewModelScope.launch {
            saveFeira(Feira(name = name), select = true)
                .onFailure { _messages.trySend(it.message ?: "Não foi possível criar a feira.") }
        }
    }

    fun onDelete(id: Long) {
        viewModelScope.launch {
            // o Resumo precisa de pelo menos uma feira para funcionar
            if (feiras.observeAll().first().size <= 1) {
                _messages.trySend("Você precisa ter pelo menos uma feira.")
                return@launch
            }
            deleteFeira(id)
                .onFailure { _messages.trySend(it.message ?: "Não foi possível excluir a feira.") }
        }
    }
}