package com.example.caixadafeirinha.presentation.util

import com.example.caixadafeirinha.domain.enumClass.ExpenseCategory
import com.example.caixadafeirinha.domain.enumClass.GoalMode
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val ptBr = Locale("pt", "BR")

fun Long.toBrl(): String = NumberFormat.getCurrencyInstance(ptBr).format(this / 100.0)

fun Long.toInputString(): String = String.format(ptBr, "%.2f", this / 100.0)

fun String.toCentsOrNull(): Long? =
    trim().replace(',', '.')
        .toBigDecimalOrNull()
        ?.multiply(BigDecimal(100))
        ?.toLong()

fun PaymentMethod.label() = when (this) {
    PaymentMethod.PIX -> "Pix"
    PaymentMethod.CASH -> "Dinheiro"
    PaymentMethod.CARD -> "Cartão"
}

fun ExpenseCategory.label() = when (this) {
    ExpenseCategory.MERCHANDISE -> "Mercadoria"
    ExpenseCategory.ORGANIZATION -> "Organização"
    ExpenseCategory.OTHER -> "Outros"
}

fun GoalMode.label() = when (this) {
    GoalMode.PROFIT -> "Lucro"
    GoalMode.REVENUE -> "Faturamento"
}
