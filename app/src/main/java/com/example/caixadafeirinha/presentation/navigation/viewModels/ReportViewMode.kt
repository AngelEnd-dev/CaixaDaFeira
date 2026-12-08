@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.repository.FeiraRepository
import com.example.caixadafeirinha.domain.useCase.ObserveCurrentFeiraIdUseCase
import com.example.caixadafeirinha.domain.useCase.ObserveFeiraSummaryUseCase
import com.example.caixadafeirinha.presentation.state.ReportUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import com.example.caixadafeirinha.domain.repository.ProductRepository
import com.example.caixadafeirinha.domain.repository.SaleRepository
import com.example.caixadafeirinha.presentation.state.buildReportExtras

@HiltViewModel
class ReportViewModel @Inject constructor(
    observeCurrentFeiraId: ObserveCurrentFeiraIdUseCase,
    feiras: FeiraRepository,
    observeSummary: ObserveFeiraSummaryUseCase,
    sales: SaleRepository,
    products: ProductRepository
) : ViewModel() {

    val state: StateFlow<ReportUiState> = observeCurrentFeiraId()
        .flatMapLatest { id ->
            if (id == null) {
                flowOf(ReportUiState())
            } else {
                combine(
                    feiras.observeById(id),
                    observeSummary(id),
                    sales.observeByFeira(id),
                    products.observeByFeira(id)
                ) { feira, summary, saleList, productList ->
                    ReportUiState(
                        feiraName = feira?.name.orEmpty(),
                        summary = summary,
                        extras = buildReportExtras(saleList, productList)
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportUiState())
}