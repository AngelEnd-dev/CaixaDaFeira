package com.example.caixadafeirinha.domain.repository

import com.example.caixadafeirinha.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeByFeira(feiraId: Long): Flow<List<Expense>>
    suspend fun save(expense: Expense): Long
    suspend fun delete(id: Long)
}