package com.example.caixadafeirinha.domain.model

import com.example.caixadafeirinha.domain.enumClass.PaymentMethod

data class Sale(
    val id: Long = 0,
    val feiraId : Long,
    val productId: Long?,
    val productName: String,
    val quantity: Int,
    val unitPriceCents: Long,
    val paymentMethod: PaymentMethod,
    val createdAt: Long = System.currentTimeMillis(),
    val discountCents: Long = 0,
    val cartId: String? = null
){
    /** Valor realmente cobrado nesta linha (já com o desconto). */
    val totalCents get() = unitPriceCents * quantity - discountCents
}
