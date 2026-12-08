@file:OptIn(ExperimentalCoroutinesApi::class)

package com.example.caixadafeirinha.presentation.navigation.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.caixadafeirinha.domain.enumClass.ExpenseCategory
import com.example.caixadafeirinha.domain.model.Expense
import com.example.caixadafeirinha.domain.repository.ExpenseRepository
import com.example.caixadafeirinha.domain.useCase.ObserveCurrentFeiraIdUseCase
import com.example.caixadafeirinha.domain.useCase.SaveExpenseUseCase
import com.example.caixadafeirinha.presentation.state.ExpenseFilter
import com.example.caixadafeirinha.presentation.state.ExpensesUiState
import com.example.caixadafeirinha.presentation.util.toCentsOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExpensesViewModel @Inject constructor(
    private val observeCurrentFeiraId: ObserveCurrentFeiraIdUseCase,
    private val expensesRepo: ExpenseRepository,
    private val saveExpense: SaveExpenseUseCase
) : ViewModel() {

    private val filter = MutableStateFlow(ExpenseFilter.ALL)

    private val allExpenses: StateFlow<List<Expense>> = observeCurrentFeiraId()
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else expensesRepo.observeByFeira(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val state: StateFlow<ExpensesUiState> = combine(allExpenses, filter) { all, f ->
        ExpensesUiState(
            expenses = when (f) {
                ExpenseFilter.ALL -> all
                ExpenseFilter.MERCHANDISE -> all.filter { it.category == ExpenseCategory.MERCHANDISE }
                ExpenseFilter.ORGANIZATION -> all.filter { it.category == ExpenseCategory.ORGANIZATION }
            },
            filter = f,
            totalCents = all.sumOf { it.amountCents } // "Total investido" = todos os gastos, mesmo filtrando
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExpensesUiState())

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    fun onFilterChange(value: ExpenseFilter) { filter.value = value }

    fun onSave(id: Long, description: String, amount: String, category: ExpenseCategory) {
        val cents = amount.toCentsOrNull()
        if (cents == null) {
            _messages.trySend("Valor inválido.")
            return
        }
        viewModelScope.launch {
            val existing = if (id != 0L) allExpenses.value.firstOrNull { it.id == id } else null
            val feiraId = existing?.feiraId ?: observeCurrentFeiraId().first()
            if (feiraId == null) {
                _messages.trySend("Crie uma feira antes de cadastrar gastos.")
                return@launch
            }
            val expense = (existing ?: Expense(
                feiraId = feiraId,
                description = "",
                category = category,
                amountCents = 0
            )).copy(description = description, category = category, amountCents = cents)

            saveExpense(expense).onFailure {
                _messages.trySend(it.message ?: "Não foi possível salvar o gasto.")
            }
        }
    }

    fun onDelete(id: Long) {
        viewModelScope.launch {
            runCatching { expensesRepo.delete(id) }
                .onFailure { _messages.trySend("Não foi possível excluir o gasto.") }
        }
    }
}