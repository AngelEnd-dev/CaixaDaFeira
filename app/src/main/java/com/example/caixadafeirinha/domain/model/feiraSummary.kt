package com.example.caixadafeirinha.domain.model

import com.example.caixadafeirinha.domain.enumClass.GoalMode
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod

data class FeiraSummary(
    val revenueCents: Long,
    val investedCents: Long,
    val profitCents: Long,
    val goalCents: Long,
    val goalMode: GoalMode,
    val goalValueCents: Long,
    val progress: Float,
    val remaininToGoalCents: Long,
    val remainingToBreakEvenCents: Long,
    val itemsSold: Int,
    val itemsInSTock: Int,
    val averageTicketCents: Long,
    val revenueByPayment: Map<PaymentMethod, Long>,
    val stockPotentialCents: Long
)

class InsufficientStockException: Exception("Estoque insuficiente")
class InvalidDataException(message: String): Exception(message)
