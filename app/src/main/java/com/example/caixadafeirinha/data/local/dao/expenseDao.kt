package com.example.caixadafeirinha.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.caixadafeirinha.data.local.entity.ExpenseEntity
import com.example.caixadafeirinha.domain.model.Expense
import kotlinx.coroutines.flow.Flow
@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE feiraId = :feiraId ORDER BY createdAt DESC")
    fun onbserveByFeira(feiraId: Long): Flow<List<ExpenseEntity>>

    @Upsert
    suspend fun upsert(expense: ExpenseEntity): Long

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun delete(id: Long)
}