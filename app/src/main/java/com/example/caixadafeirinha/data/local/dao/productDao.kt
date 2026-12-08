package com.example.caixadafeirinha.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.caixadafeirinha.data.local.entity.ProductEntity
import com.example.caixadafeirinha.domain.model.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE feiraId = :feiraId ORDER BY name" +
            " COLLATE NOCASE ")
    fun observeByFeira(feiraId: Long): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Long): ProductEntity?

    @Upsert
    suspend fun upsert(product: ProductEntity): Long

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun delete (id: Long)

    @Query("UPDATE products SET stock = stock - :qty WHERE id = :id AND stock >= :qty")
    suspend fun decreaseStock(id: Long, qty: Int): Int

    @Query("UPDATE products SET stock = stock + :qty WHERE id = :id")
    suspend fun increaseStock(id: Long, qty: Int)
}