@file:OptIn(ExperimentalCoroutinesApi::class)
package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.model.Product
import com.example.caixadafeirinha.domain.model.Sale
import com.example.caixadafeirinha.domain.repository.ProductRepository
import com.example.caixadafeirinha.domain.repository.SaleRepository
import com.example.caixadafeirinha.domain.useCase.ObserveCurrentFeiraIdUseCase
import com.example.caixadafeirinha.domain.useCase.RegisterSaleUseCase
import com.example.caixadafeirinha.domain.useCase.UndoSaleUseCase
import com.example.caixadafeirinha.presentation.state.SellUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SellViewModel @Inject constructor(
    observeCurrentFeiraId: ObserveCurrentFeiraIdUseCase,
    products: ProductRepository,
    sales: SaleRepository,
    private val registerSale: RegisterSaleUseCase,
    private val undoSale: UndoSaleUseCase
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val category = MutableStateFlow<String?>(null)
    private val payment = MutableStateFlow(PaymentMethod.PIX)

    private val productsFlow: Flow<List<Product>> = observeCurrentFeiraId()
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else products.observeByFeira(id)
        }

    private val salesFlow: Flow<List<Sale>> = observeCurrentFeiraId()
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else sales.observeByFeira(id)
        }

    val state: StateFlow<SellUiState> =
        combine(productsFlow, salesFlow, query, category, payment) { all, recent, q, cat, pay ->
            val categories = all
                .map { it.category.trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .sortedBy { it.lowercase() }
            // se a categoria escolhida sumiu (produtos apagados), volta para "Todos"
            val selected = cat?.takeIf { it in categories }

            SellUiState(
                products = all.filter { p ->
                    (q.isBlank() || p.name.contains(q.trim(), ignoreCase = true)) &&
                            (selected == null || p.category.trim() == selected)
                },
                recentSales = recent.take(10),
                query = q,
                categories = categories,
                selectedCategory = selected,
                payment = pay
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SellUiState())

    private val _messages = Channel<String>(Channel.BUFFERED)

    val messages: Flow<String> = _messages.receiveAsFlow()

    fun onQueryChange(value: String) { query.value = value }
    fun onCategoryChange(value: String?) { category.value = value }
    fun onPaymentChange(value: PaymentMethod) { payment.value = value }

    fun onSell(productId: Long, customPriceCents: Long?) {
        viewModelScope.launch {
            registerSale(
                productId = productId,
                paymentMethod = payment.value,
                quantity = 1,
                customPriceCents = customPriceCents
            ).onFailure {
                _messages.trySend(it.message ?: "Não foi possível registrar a venda.")
            }
        }
    }

    fun onUndo(saleId: Long) {
        viewModelScope.launch {
            runCatching { undoSale(saleId) }
                .onFailure { _messages.trySend("Não foi possível desfazer a venda.") }
        }
    }
}