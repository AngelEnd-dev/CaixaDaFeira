package com.example.caixadafeirinha.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.caixadafeirinha.data.local.entity.SaleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    @Query( "SELECT * FROM sales WHERE feiraId = :feiraId ORDER BY createdAt DESC")
    fun observeByFeira(feiraId: Long): Flow<List<SaleEntity>>

    @Query ("SELECT * FROM sales WHERE id = :id")
    suspend fun getById(id: Long): SaleEntity?

    @Insert
    suspend fun insert(sale: SaleEntity): Long

    @Query("DELETE FROM sales WHERE id = :id")
    suspend fun delete(id: Long)

}