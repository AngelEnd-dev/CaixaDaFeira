package com.example.caixadafeirinha.data.mapper

import com.example.caixadafeirinha.data.local.entity.ExpenseEntity
import com.example.caixadafeirinha.data.local.entity.FeiraEntity
import com.example.caixadafeirinha.data.local.entity.ProductEntity
import com.example.caixadafeirinha.data.local.entity.SaleEntity
import com.example.caixadafeirinha.domain.model.Expense
import com.example.caixadafeirinha.domain.model.Feira
import com.example.caixadafeirinha.domain.model.Product
import com.example.caixadafeirinha.domain.model.Sale

//FEIRA

//entity -> domain
fun FeiraEntity.toDomain() = Feira(
    id,
    name,
    eventDate,
    goalName,
    goalCents,
    goalMode,
    createdAt
)
//normal -> entity
fun Feira.toEntity() = FeiraEntity(
    id,
    name,
    eventDate,
    goalName,
    goalCents,
    goalMode,
    createdAt
)
//PRODUTO
fun ProductEntity.toDomain() =
    Product(
        id,
        feiraId,
        name,
        category,
        princeCents,
        costCents,
        stock,
        imagePath,
        createdAt
    )
fun Product.toEntity() =
    ProductEntity(
        id,
        feiraId,
        name,
        category,
        princeCents,
        costCents,
        stock,
        imagePath,
        createdAt
    )
fun SaleEntity.toDomain() =
    Sale(
        id,
        feiraId,
        productId,
        productName,
        quantity,
        unitPriceCents,
        paymentMethod,
        createdAt
    )
fun ExpenseEntity.toDomain() = Expense(
    id,
    feiraId,
    description,
    category,
    amountCents,
    createdAt
)
fun Expense.toEntity() = ExpenseEntity(
    id,
    feiraId,
    description,
    category,
    amountCents,
    createdAt
)