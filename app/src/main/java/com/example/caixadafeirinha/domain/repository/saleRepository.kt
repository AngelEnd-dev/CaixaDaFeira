package com.example.caixadafeirinha.domain.repository

import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.model.Sale
import kotlinx.coroutines.flow.Flow

interface SaleRepository {
    fun observeByFeira(feiraId: Long): Flow<List<Sale>>
    suspend fun registerSale(
        productId: Long, quantity: Int,
        unitPriceCents: Long,
        paymentMethod: PaymentMethod
    ): Result<Unit>
    suspend fun undoSale(saleId: Long)
}