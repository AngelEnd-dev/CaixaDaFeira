package com.example.caixadafeirinha.useCase

import com.example.caixadafeirinha.domain.enumClass.ExpenseCategory
import com.example.caixadafeirinha.domain.enumClass.GoalMode
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.model.Expense
import com.example.caixadafeirinha.domain.model.Feira
import com.example.caixadafeirinha.domain.model.Sale
import com.example.caixadafeirinha.domain.useCase.calculateSummary
import junit.framework.TestCase.assertEquals
import org.junit.Test


class CalculateSummaryTest {
    private val feira = Feira(
        id = 1,
        name = "Feirinha de Dezembro",
        goalCents = 45_000
    )

    @Test
    fun lucroEMetaBatemComOsNumerosDoDocumento() {
        val sales = listOf(
            Sale(
                feiraId = 1,
                productId = 1,
                productName = "Itens",
                quantity = 104,
                unitPriceCents = 800,
                paymentMethod = PaymentMethod.PIX
            )
        )
        val expenses = listOf(
            Expense(
                feiraId = 1,
                description = "Investimento",
                category = ExpenseCategory.MERCHANDISE,
                amountCents = 36_900
            )
        )
        val s = calculateSummary(feira, emptyList(), sales, expenses)

        assertEquals(83_200L, s.revenueCents)
        assertEquals(46_300L, s.profitCents)
        assertEquals(1f, s.progress, 0.001f)
        assertEquals(0L, s.remaininToGoalCents)
    }

    @Test
    fun metaPorFaturamentoIgnoraOsGastos() {
        val f = feira.copy(goalMode = GoalMode.REVENUE)
        val sales = listOf(
            Sale(
                feiraId = 1,
                productId = 1,
                productName = "Itens",
                quantity = 10,
                unitPriceCents = 1_000,
                paymentMethod = PaymentMethod.CASH
            )
        )
        val s = calculateSummary(f, emptyList(), sales, emptyList())

        assertEquals(10_000L, s.goalValueCents)
        assertEquals(35_000L, s.remaininToGoalCents)
    }
}
