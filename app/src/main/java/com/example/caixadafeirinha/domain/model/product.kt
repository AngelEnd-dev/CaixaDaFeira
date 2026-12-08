package com.example.caixadafeirinha.domain.model

data class Product(
    val id: Long = 0,
    val feiraId: Long,
    val name: String,
    val category: String = "",
    val princeCents: Long?,
    val costCents: Long = 0,
    val stock: Int = 0,
    val imagePath: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
