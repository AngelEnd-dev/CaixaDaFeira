package com.example.caixadafeirinha.domain.useCase


import com.example.caixadafeirinha.domain.enumClass.GoalMode
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.model.Expense
import com.example.caixadafeirinha.domain.model.Feira
import com.example.caixadafeirinha.domain.model.FeiraSummary
import com.example.caixadafeirinha.domain.model.InvalidDataException
import com.example.caixadafeirinha.domain.model.Product
import com.example.caixadafeirinha.domain.model.Sale
import com.example.caixadafeirinha.domain.repository.ExpenseRepository
import com.example.caixadafeirinha.domain.repository.FeiraRepository
import com.example.caixadafeirinha.domain.repository.ImageStorage
import com.example.caixadafeirinha.domain.repository.ProductRepository
import com.example.caixadafeirinha.domain.repository.SaleRepository
import com.example.caixadafeirinha.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import javax.inject.Inject


class ObserveCurrentFeiraIdUseCase @Inject constructor(
    private val feiras: FeiraRepository,
    private val settings: SettingsRepository
) {
    operator fun invoke(): Flow<Long?> =
        combine(feiras.observeAll(), settings.selecteFeiraId) { list, selected ->
            list.firstOrNull { it.id == selected }?.id ?: list.firstOrNull()?.id
        }.distinctUntilChanged()
}

class DeleteFeiraUseCase @Inject constructor(
    private val feiras: FeiraRepository,
    private val products: ProductRepository,
    private val images: ImageStorage
) {
    suspend operator fun invoke(id: Long): Result<Unit> = runCatching {
        products.observeByFeira(id).first().forEach { product ->
            product.imagePath?.let { images.delete(it) }
        }
        feiras.delete(id)
    }
}

//registra uma venda

class RegisterSaleUseCase @Inject constructor(
    private val products: ProductRepository,
    private val sales: SaleRepository
){
    suspend operator fun invoke(
        productId: Long,
        paymentMethod: PaymentMethod,
        quantity: Int = 1,
        customPriceCents: Long? = null
    ): Result<Unit> {
        if(quantity <= 0) return Result.failure(InvalidDataException("Quantidade inválida"))
        val product = products.getById(productId)
            ?: return Result.failure(InvalidDataException("Produto não encontrado"))
        val price = customPriceCents ?: product.princeCents
        ?: return Result.failure(InvalidDataException("Informe o preço da venda"))
        if(price < 0) return Result.failure(InvalidDataException("Preço inválidp"))
        return sales.registerSale(productId, quantity, price, paymentMethod)
    }
}
class UndoSaleUseCase @Inject constructor(
    private val sales: SaleRepository
){
    suspend operator fun invoke(saleId: Long) = sales.undoSale(saleId)
}
class SaveProductUseCase @Inject constructor(
    private val products: ProductRepository
) {
    suspend operator fun invoke(product: Product): Result<Long> {
        if (product.name.isBlank()) return Result.failure(InvalidDataException("Informe o nome"))
        if (product.stock < 0) return Result.failure(InvalidDataException("Estoque inválido"))
        if ((product.princeCents ?: 0L) < 0 || product.costCents < 0)
            return Result.failure(InvalidDataException("Valor inválido"))
        return runCatching { products.save(product.copy(name =
            product.name.trim())) }
    }
}
class SaveExpenseUseCase @Inject constructor(
    private val expenses: ExpenseRepository
) {
    suspend operator fun invoke(expense: Expense): Result<Long> {
        if (expense.description.isBlank())
            return Result.failure(InvalidDataException("Informe a descrição"))
                if (expense.amountCents <= 0)
                    return Result.failure(InvalidDataException("Informe o valor"))
                return runCatching { expenses.save(expense.copy(description = expense.description.trim())) }
    }
}
class SaveFeiraUseCase @Inject constructor(
    private val feiras: FeiraRepository,
    private val settings: SettingsRepository
) {
    suspend operator fun invoke(feira: Feira, select: Boolean = false):
            Result<Long> {
        if (feira.name.isBlank())
            return Result.failure(InvalidDataException("Informe o nome da feira"))
                if (feira.goalCents < 0) return Result.failure(InvalidDataException("Meta inválida"))
                return runCatching {
                    feiras.save(feira.copy(name = feira.name.trim())).also { id ->
                        if (select) settings.setSeletcedFeiraId(id)
                    }
                }
    }
}
fun calculateSummary(
    feira: Feira,
    products: List<Product>,
    sales: List<Sale>,
    expenses: List<Expense>
): FeiraSummary {
    val revenue = sales.sumOf { it.totalCents }
    val invested = expenses.sumOf { it.amountCents }
    val profit = revenue - invested
    val goalValue = if (feira.goalMode == GoalMode.PROFIT) profit else
        revenue
    val progress = if (feira.goalCents > 0)
        (goalValue.toFloat() / feira.goalCents).coerceIn(0f, 1f) else 0f
    val itemsSold = sales.sumOf { it.quantity }
    return FeiraSummary(
        revenueCents = revenue,
        investedCents = invested,
        profitCents = profit,
        goalCents = feira.goalCents,
        goalMode = feira.goalMode,
        goalValueCents = goalValue,
        progress = progress,
        remaininToGoalCents = (feira.goalCents - goalValue).coerceAtLeast(0L),
    remainingToBreakEvenCents = (invested - revenue).coerceAtLeast(0L),
    itemsSold = itemsSold,
    itemsInSTock = products.sumOf { it.stock },
    averageTicketCents = if (itemsSold > 0) revenue / itemsSold else 0L,
    revenueByPayment = sales.groupBy { it.paymentMethod }.mapValues { (_, list) -> list.sumOf { it.totalCents } },
    stockPotentialCents = products.sumOf { (it.princeCents ?: 0L) *
            it.stock }
    )
}
class ObserveFeiraSummaryUseCase @Inject constructor(
    private val feiras: FeiraRepository,
    private val products: ProductRepository,
    private val sales: SaleRepository,
    private val expenses: ExpenseRepository
) {
    operator fun invoke(feiraId: Long): Flow<FeiraSummary?> = combine(
        feiras.observeById(feiraId),
        products.observeByFeira(feiraId),
        sales.observeByFeira(feiraId),
        expenses.observeByFeira(feiraId)
    ) { feira, prods, sls, exps ->
        feira?.let { calculateSummary(it, prods, sls, exps) }
    }
}
