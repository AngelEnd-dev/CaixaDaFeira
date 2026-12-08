package com.example.caixadafeirinha.domain.model

import com.example.caixadafeirinha.domain.enumClass.GoalMode

data class Feira(
    val id: Long = 0,
    val name: String,
    val eventDate: Long? = null,
    val goalName: String = "",
    val goalCents: Long = 0,
    val goalMode: GoalMode = GoalMode.PROFIT,
    val createdAt: Long = System.currentTimeMillis()
)
