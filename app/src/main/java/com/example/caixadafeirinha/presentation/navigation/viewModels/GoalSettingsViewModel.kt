package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.enumClass.GoalMode
import com.example.caixadafeirinha.domain.model.Feira
import com.example.caixadafeirinha.domain.repository.FeiraRepository
import com.example.caixadafeirinha.domain.useCase.ObserveCurrentFeiraIdUseCase
import com.example.caixadafeirinha.domain.useCase.SaveFeiraUseCase
import com.example.caixadafeirinha.presentation.state.GoalSettingsUiState
import com.example.caixadafeirinha.presentation.util.toCentsOrNull
import com.example.caixadafeirinha.presentation.util.toInputString
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GoalSettingsViewModel @Inject constructor(
    private val observeCurrentFeiraId: ObserveCurrentFeiraIdUseCase,
    private val feiras: FeiraRepository,
    private val saveFeira: SaveFeiraUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GoalSettingsUiState())
    val state: StateFlow<GoalSettingsUiState> = _state.asStateFlow()

    private val _done = Channel<Unit>(Channel.BUFFERED)
    /** Dispara quando salvou com sucesso: volte a tela. */
    val done: Flow<Unit> = _done.receiveAsFlow()

    private var original: Feira? = null

    init {
        viewModelScope.launch {
            val id = observeCurrentFeiraId().first() ?: return@launch
            val feira = feiras.observeById(id).first() ?: return@launch
            original = feira
            _state.value = GoalSettingsUiState(
                feiraName = feira.name,
                goalName = feira.goalName,
                goalValue = if (feira.goalCents == 0L) "" else feira.goalCents.toInputString(),
                goalMode = feira.goalMode
            )
        }
    }

    private fun edit(block: GoalSettingsUiState.() -> GoalSettingsUiState) {
        _state.update { it.block().copy(error = null) }
    }

    fun onFeiraName(value: String) = edit { copy(feiraName = value) }
    fun onGoalName(value: String) = edit { copy(goalName = value) }
    fun onGoalValue(value: String) = edit { copy(goalValue = value) }
    fun onMode(value: GoalMode) = edit { copy(goalMode = value) }

    fun onSave() {
        val base = original ?: return
        val s = _state.value

        // vazio = sem meta (0). Texto que não é número = erro.
        val goalCents = if (s.goalValue.isBlank()) 0L else s.goalValue.toCentsOrNull()
        if (goalCents == null) {
            _state.update { it.copy(error = "Valor da meta inválido.") }
            return
        }

        viewModelScope.launch {
            saveFeira(
                base.copy(
                    name = s.feiraName,
                    goalName = s.goalName.trim(),
                    goalCents = goalCents,
                    goalMode = s.goalMode
                )
            )
                .onSuccess { _done.trySend(Unit) }
                .onFailure { e ->
                    _state.update { it.copy(error = e.message ?: "Não foi possível salvar.") }
                }
        }
    }
}