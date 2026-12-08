package com.example.caixadafeirinha.domain.repository

import com.example.caixadafeirinha.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun observeByFeira(feiraId: Long): Flow<List<Product>>
    suspend fun getById(id: Long): Product?
    suspend fun save(product: Product): Long
    suspend fun delete(id: Long)
    suspend fun addStock(id: Long, quantity: Int)
}