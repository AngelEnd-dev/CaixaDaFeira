package com.example.caixadafeirinha.presentation.util

import com.example.caixadafeirinha.domain.enumClass.ExpenseCategory
import com.example.caixadafeirinha.domain.enumClass.GoalMode
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.enumClass.ThemeMode
import com.example.caixadafeirinha.ui.theme.LocalPrivacyMode
import androidx.compose.runtime.Composable
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val ptBr = Locale("pt", "BR")

fun Long.toBrl(): String = NumberFormat.getCurrencyInstance(ptBr).format(this / 100.0)

const val HIDDEN_MONEY = "R$ •••••"

/** Igual ao toBrl(), mas mostra "R$ •••••" quando o modo privacidade está ligado. */
@Composable
fun Long.toBrlOrHidden(): String = if (LocalPrivacyMode.current) HIDDEN_MONEY else toBrl()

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

fun ThemeMode.label() = when (this) {
    ThemeMode.DARK -> "Escuro"
    ThemeMode.LIGHT -> "Claro"
    ThemeMode.SUN -> "Modo sol"
}