package com.example.caixadafeirinha.presentation.state

import com.example.caixadafeirinha.domain.model.Product
import com.example.caixadafeirinha.domain.model.Sale
import java.util.Calendar

data class ProductSalesStat(
    val name: String,
    val quantity: Int,
    val revenueCents: Long,
    val profitCents: Long?
)

data class StockLeftover(val name: String, val stock: Int)

data class ReportExtras(
    val salesCount: Int = 0,
    val biggestSaleCents: Long = 0L,
    val topSellers: List<ProductSalesStat> = emptyList(),
    val mostProfitable: ProductSalesStat? = null,
    val mostLeftover: StockLeftover? = null,
    val soldOut: List<String> = emptyList(),
    val peakHour: Int? = null,
    val peakHourSales: Int = 0,
    val stockCostCents: Long = 0L
)

private fun hourOf(millis: Long): Int =
    Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.HOUR_OF_DAY)

fun buildReportExtras(sales: List<Sale>, products: List<Product>): ReportExtras {
    val costById = products.associate { it.id to it.costCents }
    fun costOf(sale: Sale): Long = sale.productId?.let { costById[it] } ?: 0L

    val stats = sales.groupBy { it.productName }.map { (name, list) ->
        // lucro só conta vendas de produtos com custo preenchido
        val withCost = list.filter { costOf(it) > 0L }
        ProductSalesStat(
            name = name,
            quantity = list.sumOf { it.quantity },
            revenueCents = list.sumOf { it.totalCents },
            profitCents = if (withCost.isEmpty()) null
            else withCost.sumOf { (it.unitPriceCents - costOf(it)) * it.quantity }
        )
    }

    val peak = sales.groupingBy { hourOf(it.createdAt) }.eachCount().maxByOrNull { it.value }

    return ReportExtras(
        salesCount = sales.size,
        biggestSaleCents = sales.maxOfOrNull { it.totalCents } ?: 0L,
        topSellers = stats
            .sortedWith(
                compareByDescending<ProductSalesStat> { it.quantity }
                    .thenByDescending { it.revenueCents }
            )
            .take(3),
        mostProfitable = stats.filter { it.profitCents != null }.maxByOrNull { it.profitCents ?: 0L },
        mostLeftover = products.filter { it.stock > 0 }.maxByOrNull { it.stock }
            ?.let { StockLeftover(it.name, it.stock) },
        soldOut = products.filter { it.stock <= 0 }.map { it.name },
        peakHour = peak?.key,
        peakHourSales = peak?.value ?: 0,
        stockCostCents = products.sumOf { it.costCents * it.stock }
    )
}