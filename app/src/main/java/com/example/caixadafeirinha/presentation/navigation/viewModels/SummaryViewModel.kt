package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.repository.FeiraRepository
import com.example.caixadafeirinha.domain.useCase.ObserveCurrentFeiraIdUseCase
import com.example.caixadafeirinha.domain.useCase.ObserveFeiraSummaryUseCase
import com.example.caixadafeirinha.presentation.state.SummaryUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SummaryViewModel @Inject constructor(
    observeCurrentFeiraId: ObserveCurrentFeiraIdUseCase,
    feiras: FeiraRepository,
    observeSummary: ObserveFeiraSummaryUseCase
): ViewModel(){
    val state: StateFlow<SummaryUiState> =
        observeCurrentFeiraId()
            .flatMapLatest { id ->
                if(id == null){
                    flowOf(SummaryUiState())
                }else {
                    combine(
                        feiras.observeById(id),
                        observeSummary(id)
                    ) { feira, summary ->
                        SummaryUiState(
                            feiraName = feira?.name.orEmpty(),
                            goalName = feira?.goalName.orEmpty(),
                            summary = summary
                        )
                    }
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.Companion.WhileSubscribed(5_000), SummaryUiState()
            )
}