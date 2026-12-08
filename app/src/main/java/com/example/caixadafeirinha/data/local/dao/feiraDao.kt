package com.example.caixadafeirinha.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.caixadafeirinha.data.local.entity.FeiraEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FeiraDao {
    @Query("SELECT * FROM feiras ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FeiraEntity>>

    @Query("SELECT * FROM feiras WHERE id = :id")
    fun onserveById(id: Long): Flow<FeiraEntity?>

    @Upsert
    suspend fun upsert(feira: FeiraEntity): Long

    @Query("DELETE FROM feiras WHERE id = :id")
    suspend fun delete(id: Long)
}