package com.example.caixadafeirinha.presentation.state

import com.example.caixadafeirinha.domain.enumClass.GoalMode
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.model.Expense
import com.example.caixadafeirinha.domain.model.Feira
import com.example.caixadafeirinha.domain.model.FeiraSummary
import com.example.caixadafeirinha.domain.model.Product
import com.example.caixadafeirinha.domain.model.Sale

enum class StockFilter(val label: String) {
    ALL("Todos"), IN_STOCK("Em estoque"), OUT("Esgotados")
} //filtro do estoque
enum class ExpenseFilter(val label: String) {
    ALL("Todos"), MERCHANDISE("Mercadorias"), ORGANIZATION("Organização")
}//filtro dos gastos
data class SummaryUiState(
    val feiraName: String = "",
    val goalName: String = "",
    val summary: FeiraSummary? = null
)
data class SellUiState(
    val products: List<Product> = emptyList(),
    val recentSales: List<Sale> = emptyList(),
    val query: String = "",
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val payment: PaymentMethod = PaymentMethod.PIX
)
data class ProductsUiState(
    val products: List<Product> = emptyList(),
    val filter: StockFilter = StockFilter.ALL,
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null
)
data class ExpensesUiState(
    val expenses: List<Expense> = emptyList(),
    val filter: ExpenseFilter = ExpenseFilter.ALL,
    val totalCents: Long = 0
)
data class ProductFormUiState(
    val isEditing: Boolean = false,
    val name: String = "",
    val category: String = "",
    val price: String = "",
    val cost: String = "",
    val stock: String = "",
    val imageModel: String? = null,
    val error: String? = null
)
data class GoalSettingsUiState(
    val feiraName: String = "",
    val goalName: String = "",
    val goalValue: String = "",
    val goalMode: GoalMode = GoalMode.PROFIT,
    val error: String? = null
)
data class FeirasUiState(
    val feiras: List<Feira> = emptyList(),
    val selectedId: Long? = null
)
data class ReportUiState(
    val feiraName: String = "",
    val summary: FeiraSummary? = null,
    val extras: ReportExtras = ReportExtras()
)

