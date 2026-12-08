@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.model.Product
import com.example.caixadafeirinha.domain.repository.ImageStorage
import com.example.caixadafeirinha.domain.repository.ProductRepository
import com.example.caixadafeirinha.domain.useCase.ObserveCurrentFeiraIdUseCase
import com.example.caixadafeirinha.domain.useCase.SaveProductUseCase
import com.example.caixadafeirinha.presentation.state.ProductFormUiState
import com.example.caixadafeirinha.presentation.util.toCentsOrNull
import com.example.caixadafeirinha.presentation.util.toInputString
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeCurrentFeiraId: ObserveCurrentFeiraIdUseCase,
    private val products: ProductRepository,
    private val saveProduct: SaveProductUseCase,
    private val imageStorage: ImageStorage
) : ViewModel() {

    private val productId: Long = savedStateHandle.get<Long>("productId") ?: 0L
    private var original: Product? = null
    private var saving = false

    private val _state = MutableStateFlow(ProductFormUiState(isEditing = productId != 0L))
    val state: StateFlow<ProductFormUiState> = _state.asStateFlow()

    private val _done = Channel<Unit>(Channel.BUFFERED)

    val done: Flow<Unit> = _done.receiveAsFlow()

    val usedCategories: StateFlow<List<String>> = observeCurrentFeiraId()
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else products.observeByFeira(id)
        }
        .map { list -> list.map { it.category.trim() }.filter { it.isNotBlank() }.distinct() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        if (productId != 0L) {
            viewModelScope.launch {
                val p = products.getById(productId) ?: return@launch
                original = p
                _state.value = ProductFormUiState(
                    isEditing = true,
                    name = p.name,
                    category = p.category,
                    price = p.princeCents?.toInputString().orEmpty(),
                    cost = if (p.costCents == 0L) "" else p.costCents.toInputString(),
                    stock = p.stock.toString(),
                    imageModel = p.imagePath
                )
            }
        }
    }

    private fun edit(block: ProductFormUiState.() -> ProductFormUiState) {
        _state.update { it.block().copy(error = null) }
    }

    private fun showError(message: String) {
        _state.update { it.copy(error = message) }
    }

    fun onName(value: String) = edit { copy(name = value) }
    fun onCategory(value: String) = edit { copy(category = value) }
    fun onPrice(value: String) = edit { copy(price = value) }
    fun onCost(value: String) = edit { copy(cost = value) }
    fun onStock(value: String) = edit { copy(stock = value) }
    fun onImage(uri: String?) = edit { copy(imageModel = uri) }

    fun onSave() {
        if (saving) return
        val s = _state.value

        if (s.name.isBlank()) { showError("Informe o nome do produto."); return }

        val price = if (s.price.isBlank()) null else s.price.toCentsOrNull()
        if (s.price.isNotBlank() && price == null) { showError("Preço inválido."); return }

        val cost = if (s.cost.isBlank()) 0L else s.cost.toCentsOrNull()
        if (cost == null) { showError("Custo inválido."); return }

        val stock = if (s.stock.isBlank()) 0 else s.stock.trim().toIntOrNull()
        if (stock == null) { showError("Estoque inválido."); return }

        saving = true
        viewModelScope.launch {
            var copiedPath: String? = null
            try {

                val picked = s.imageModel?.takeIf { !it.startsWith("/") }
                val imagePath: String? = when {
                    s.imageModel == null -> null
                    picked == null -> s.imageModel
                    else -> {
                        copiedPath = imageStorage.saveFromUri(picked)
                        copiedPath ?: run {
                            showError("Não foi possível salvar a imagem.")
                            return@launch
                        }
                    }
                }

                val old = original
                val feiraId = old?.feiraId ?: observeCurrentFeiraId().first()
                if (feiraId == null) {
                    copiedPath?.let { imageStorage.delete(it) }
                    showError("Crie uma feira antes de cadastrar produtos.")
                    return@launch
                }

                val product = (old ?: Product(feiraId = feiraId, name = "", princeCents = null)).copy(
                    name = s.name,
                    category = s.category.trim(),
                    princeCents = price,
                    costCents = cost,
                    stock = stock,
                    imagePath = imagePath
                )

                saveProduct(product)
                    .onSuccess { _done.trySend(Unit) }
                    .onFailure { e ->
                        copiedPath?.let { imageStorage.delete(it) }
                        showError(e.message ?: "Não foi possível salvar.")
                    }
            } finally {
                saving = false
            }
        }
    }

    fun onDelete() {
        if (productId == 0L) return
        viewModelScope.launch {
            runCatching { products.delete(productId) }
                .onSuccess { _done.trySend(Unit) }
                .onFailure { showError(it.message ?: "Não foi possível excluir.") }
        }
    }
}