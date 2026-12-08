package com.example.caixadafeirinha.data.repository

import com.example.caixadafeirinha.data.local.AppDatabse
import com.example.caixadafeirinha.data.mapper.toDomain
import com.example.caixadafeirinha.data.mapper.toEntity
import com.example.caixadafeirinha.domain.model.Expense
import com.example.caixadafeirinha.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ExpenseRepositoryImpl @Inject constructor(
    db: AppDatabse
): ExpenseRepository {
    private val dao = db.ExpenseDao()
    override fun observeByFeira(feiraId: Long) =
        dao.onbserveByFeira(feiraId).map { l ->
            l.map {
                it.toDomain()
            }
        }

    override suspend fun save(expense: Expense): Long {
        val rowId = dao.upsert(expense.toEntity())
        return if (expense.id != 0L) expense.id else rowId
    }

    override suspend fun delete(id: Long) = dao.delete(id)
}