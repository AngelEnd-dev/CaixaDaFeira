package com.example.caixadafeirinha.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.caixadafeirinha.domain.enumClass.FeiraStatus
import com.example.caixadafeirinha.domain.enumClass.GoalMode

@Entity(tableName = "feiras")
data class FeiraEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val eventDate: Long?,
    val goalName: String,
    val goalCents: Long,
    val goalMode: GoalMode,
    val createdAt: Long,
    // --- v2 ---
    val location: String = "",
    val status: FeiraStatus = FeiraStatus.ACTIVE,
    val closedAt: Long? = null
)
