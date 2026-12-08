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
    id = id,
    name = name,
    eventDate = eventDate,
    goalName = goalName,
    goalCents = goalCents,
    goalMode = goalMode,
    createdAt = createdAt,
    location = location,
    status = status,
    closedAt = closedAt
)
//normal -> entity
fun Feira.toEntity() = FeiraEntity(
    id = id,
    name = name,
    eventDate = eventDate,
    goalName = goalName,
    goalCents = goalCents,
    goalMode = goalMode,
    createdAt = createdAt,
    location = location,
    status = status,
    closedAt = closedAt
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
        id = id,
        feiraId = feiraId,
        productId = productId,
        productName = productName,
        quantity = quantity,
        unitPriceCents = unitPriceCents,
        paymentMethod = paymentMethod,
        createdAt = createdAt,
        discountCents = discountCents,
        cartId = cartId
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