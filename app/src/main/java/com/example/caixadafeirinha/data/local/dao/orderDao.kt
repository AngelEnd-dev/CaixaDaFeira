package com.example.caixadafeirinha.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.caixadafeirinha.data.local.entity.OrderEntity
import com.example.caixadafeirinha.data.local.entity.OrderItemEntity
import com.example.caixadafeirinha.data.local.entity.OrderWithItems
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getById(id: Long): OrderWithItems?

    @Upsert
    suspend fun upsert(order: OrderEntity): Long

    @Insert
    suspend fun insertItems(items: List<OrderItemEntity>)

    @Query("DELETE FROM order_items WHERE orderId = :orderId")
    suspend fun deleteItems(orderId: Long)

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun delete(id: Long)
}
