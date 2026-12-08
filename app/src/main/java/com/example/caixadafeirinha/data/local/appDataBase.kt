package com.example.caixadafeirinha.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.caixadafeirinha.data.local.dao.ExpenseDao
import com.example.caixadafeirinha.data.local.dao.FeiraDao
import com.example.caixadafeirinha.data.local.dao.ProductDao
import com.example.caixadafeirinha.data.local.dao.SaleDao
import com.example.caixadafeirinha.data.local.entity.ExpenseEntity
import com.example.caixadafeirinha.data.local.entity.FeiraEntity
import com.example.caixadafeirinha.data.local.entity.ProductEntity
import com.example.caixadafeirinha.data.local.entity.SaleEntity

@Database(
    entities = [FeiraEntity::class, ProductEntity::class, SaleEntity::class, ExpenseEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabse: RoomDatabase(){
    abstract fun feiraDao(): FeiraDao
    abstract fun ProductDao(): ProductDao
    abstract fun SaleDao(): SaleDao
    abstract fun ExpenseDao(): ExpenseDao
}