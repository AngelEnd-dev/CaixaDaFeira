@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.model.Product
import com.example.caixadafeirinha.domain.repository.ProductRepository
import com.example.caixadafeirinha.domain.useCase.ObserveCurrentFeiraIdUseCase
import com.example.caixadafeirinha.presentation.state.ProductsUiState
import com.example.caixadafeirinha.presentation.state.StockFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductsViewModel @Inject constructor(
    observeCurrentFeiraId: ObserveCurrentFeiraIdUseCase,
    private val products: ProductRepository
) : ViewModel() {

    private val filter = MutableStateFlow(StockFilter.ALL)
    private val category = MutableStateFlow<String?>(null)

    private val allProducts: Flow<List<Product>> = observeCurrentFeiraId()
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else products.observeByFeira(id)
        }

    val state: StateFlow<ProductsUiState> =
        combine(allProducts, filter, category) { all, f, cat ->
            // categorias vêm da lista completa, pra os chips não sumirem ao filtrar
            val categories = all.map { it.category }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
            val selectedCat = cat?.takeIf { it in categories }

            ProductsUiState(
                products = all
                    .filter { selectedCat == null || it.category == selectedCat }
                    .filter {
                        when (f) {
                            StockFilter.ALL -> true
                            StockFilter.IN_STOCK -> it.stock > 0
                            StockFilter.OUT -> it.stock <= 0
                        }
                    },
                filter = f,
                categories = categories,
                selectedCategory = selectedCat
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProductsUiState())

    fun onFilterChange(value: StockFilter) {
        filter.value = value
    }

    fun onCategoryChange(value: String?) {
        category.value = value
    }

    fun onDelete(productId: Long) {
        viewModelScope.launch { products.delete(productId) }
    }
}