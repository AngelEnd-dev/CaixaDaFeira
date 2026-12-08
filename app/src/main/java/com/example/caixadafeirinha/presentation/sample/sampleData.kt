package com.example.caixadafeirinha.presentation.sample

import com.example.caixadafeirinha.domain.enumClass.ExpenseCategory
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.model.Expense
import com.example.caixadafeirinha.domain.model.Feira
import com.example.caixadafeirinha.domain.model.Product
import com.example.caixadafeirinha.domain.model.Sale
import com.example.caixadafeirinha.domain.useCase.calculateSummary
import com.example.caixadafeirinha.presentation.state.FeirasUiState
import com.example.caixadafeirinha.presentation.state.GoalSettingsUiState
import com.example.caixadafeirinha.presentation.state.ProductFormUiState
import com.example.caixadafeirinha.presentation.state.ReportUiState
import com.example.caixadafeirinha.presentation.state.SellUiState
import com.example.caixadafeirinha.presentation.state.SummaryUiState
import com.example.caixadafeirinha.presentation.util.toInputString

//preview
object SampleData {
    val feira = Feira(
        id = 1, name = "Feirinha de Dezembro",
        goalName = "Máquina de botons", goalCents = 45_000
    )
    private fun product(id: Long, name: String, category: String, price:
    Long?, stock: Int) =
        Product(
            id = id,
            feiraId = 1,
            name = name,
            category = category,
            princeCents = price,
            stock = stock
        )
    val products = listOf(
        product(1, "Kit botton + chaveiro phone", "Kits", 800, 5),
        product(2, "Chaveiro capivara", "Chaveiros", 800, 12),
        product(3, "Totem Naruto", "Totens", 700, 8),
        product(4, "Quadro de gato", "Quadros", 700, 10),
        product(5, "Bottons variados", "Bottons", 500, 15),
        product(6, "Quadros de anime", "Quadros", 1_500, 20),
        product(7, "Action figures Demon Slayer", "Figures", 3_500, 8),
        product(8, "Totens Alien Stage", "Totens", 1_000, 6),
        product(9, "Itens Pokémon", "Pokémon", null, 6),
        product(10, "Mangá 1945", "Mangás", 2_500, 0)
    )
    val sales = listOf(
        Sale(
            id = 3, feiraId = 1, productId = 6, productName = "Quadros de anime",
                    quantity = 1, unitPriceCents = 1_500, paymentMethod =
                PaymentMethod.CARD
        ),
        Sale(
            id = 2, feiraId = 1, productId = 2, productName = "Chaveiro capivara",
                    quantity = 2, unitPriceCents = 800, paymentMethod =
                PaymentMethod.CASH
        ),
        Sale(
            id = 1, feiraId = 1, productId = 1, productName = "Kit botton + chaveiro phone",
                    quantity = 3, unitPriceCents = 800, paymentMethod = PaymentMethod.PIX
    )
    )
    val expenses = listOf(
        Expense(
            id = 1, feiraId = 1, description = "Bottons variados",
            category = ExpenseCategory.MERCHANDISE, amountCents = 2_200
        ),
        Expense(
            id = 2, feiraId = 1, description = "Quadros de anime (1º lote)",
            category = ExpenseCategory.MERCHANDISE, amountCents = 1_900
        ),
        Expense(
            id = 3, feiraId = 1, description = "Chaveiros capivara",
            category = ExpenseCategory.MERCHANDISE, amountCents = 3_400
        ),
        Expense(
            id = 4, feiraId = 1, description = "Sacolas (50 unidades)",
            category = ExpenseCategory.ORGANIZATION, amountCents = 1_000
        ),
        Expense(
            id = 5, feiraId = 1, description = "Expositor escada",
            category = ExpenseCategory.ORGANIZATION, amountCents = 1_200
        )
    )
    private val summary = calculateSummary(feira, products, sales, expenses)
    val summaryState = SummaryUiState(feira.name, feira.goalName, summary)
    val sell = SellUiState(
        products = products,
        recentSales = sales,
        categories = products.map { it.category }.distinct()
    )
    val goal = GoalSettingsUiState(
        feiraName = feira.name,
        goalName = feira.goalName,
        goalValue = feira.goalCents.toInputString(),
        goalMode = feira.goalMode
    )
    val feiras = FeirasUiState(
        feiras = listOf(feira, Feira(id = 2, name = "Feira de Natal")), selectedId = 1)
    val report = ReportUiState(feira.name, summary)

    fun formFor(id: Long): ProductFormUiState {
        val p = products.find { it.id == id } ?: return ProductFormUiState()
        return ProductFormUiState(
            isEditing = true,
            name = p.name,
            category = p.category,
            price = p.princeCents?.toInputString() ?: "",
            cost = p.costCents.toInputString(),
            stock = p.stock.toString(),
            imageModel = p.imagePath
        )
    }
}