package com.example.caixadafeirinha.domain.repository

import com.example.caixadafeirinha.domain.model.Feira
import kotlinx.coroutines.flow.Flow

interface FeiraRepository {
    fun observeAll(): Flow<List<Feira>>
    fun observeById(id: Long): Flow<Feira?>
    suspend fun save(feira: Feira): Long
    suspend fun delete(id: Long)
}