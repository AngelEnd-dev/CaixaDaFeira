package com.example.caixadafeirinha.useCase

import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.model.Sale
import junit.framework.TestCase.assertEquals
import org.junit.Test

class SaleTotalTest {
    private fun sale(qty: Int, unit: Long, discount: Long = 0) = Sale(
        feiraId = 1, productId = 1, productName = "Chaveiro",
        quantity = qty, unitPriceCents = unit,
        paymentMethod = PaymentMethod.PIX, discountCents = discount
    )

    @Test
    fun vendaSemDescontoMantemOTotalAntigo() {
        assertEquals(2_400L, sale(qty = 3, unit = 800).totalCents)
    }

    @Test
    fun descontoReduzOTotalDaLinha() {
        assertEquals(2_500L, sale(qty = 3, unit = 1_000, discount = 500).totalCents)
    }
}
