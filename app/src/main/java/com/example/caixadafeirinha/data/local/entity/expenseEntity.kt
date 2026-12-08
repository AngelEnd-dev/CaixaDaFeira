package com.example.caixadafeirinha.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.caixadafeirinha.domain.enumClass.ExpenseCategory

@Entity(
    tableName = "expenses",
    foreignKeys = [ForeignKey(
        entity = FeiraEntity::class, parentColumns = ["id"],
        childColumns = ["feiraId"], onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("feiraId")]
)

data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val feiraId: Long,
    val description: String,
    val category: ExpenseCategory,
    val amountCents: Long,
    val createdAt: Long
)