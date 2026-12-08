package com.example.caixadafeirinha.domain.model

import com.example.caixadafeirinha.domain.enumClass.ExpenseCategory

data class Expense(
    val id: Long = 0,
    val feiraId: Long,
    val description: String,
    val category: ExpenseCategory,
    val amountCents: Long,
    val createdAt: Long = System.currentTimeMillis()
)
