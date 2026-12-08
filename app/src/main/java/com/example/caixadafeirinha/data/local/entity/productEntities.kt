package com.example.caixadafeirinha.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "products",
    foreignKeys = [ForeignKey(
        entity = FeiraEntity::class, parentColumns = ["id"],
        childColumns = ["feiraId"], onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("feiraId")]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val feiraId: Long,
    val name: String,
    val category: String,
    val princeCents: Long?,
    val costCents: Long,
    val stock: Int,
    val imagePath: String?,
    val createdAt: Long
)