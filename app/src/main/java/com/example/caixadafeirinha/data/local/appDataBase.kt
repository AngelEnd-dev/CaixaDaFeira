package com.example.caixadafeirinha.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.caixadafeirinha.data.local.dao.ExpenseDao
import com.example.caixadafeirinha.data.local.dao.FeiraDao
import com.example.caixadafeirinha.data.local.dao.NoteDao
import com.example.caixadafeirinha.data.local.dao.OrderDao
import com.example.caixadafeirinha.data.local.dao.ProductDao
import com.example.caixadafeirinha.data.local.dao.SaleDao
import com.example.caixadafeirinha.data.local.entity.ExpenseEntity
import com.example.caixadafeirinha.data.local.entity.FeiraEntity
import com.example.caixadafeirinha.data.local.entity.NoteEntity
import com.example.caixadafeirinha.data.local.entity.OrderEntity
import com.example.caixadafeirinha.data.local.entity.OrderItemEntity
import com.example.caixadafeirinha.data.local.entity.ProductEntity
import com.example.caixadafeirinha.data.local.entity.SaleEntity

const val DB_NAME = "caixa_feirinha.db"
const val DB_VERSION = 2

@Database(
    entities = [
        FeiraEntity::class,
        ProductEntity::class,
        SaleEntity::class,
        ExpenseEntity::class,
        NoteEntity::class,
        OrderEntity::class,
        OrderItemEntity::class
    ],
    version = DB_VERSION,
    exportSchema = true
)
abstract class AppDatabse: RoomDatabase(){
    abstract fun feiraDao(): FeiraDao
    abstract fun ProductDao(): ProductDao
    abstract fun SaleDao(): SaleDao
    abstract fun ExpenseDao(): ExpenseDao
    abstract fun noteDao(): NoteDao
    abstract fun orderDao(): OrderDao
}
