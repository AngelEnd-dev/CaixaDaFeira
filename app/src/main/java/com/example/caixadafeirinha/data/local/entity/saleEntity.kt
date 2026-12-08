package com.example.caixadafeirinha.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod

@Entity(
    tableName = "sales",
    foreignKeys = [
    ForeignKey(entity = FeiraEntity::class, parentColumns = ["id"],
        childColumns = ["feiraId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = ProductEntity::class, parentColumns = ["id"],
            childColumns = ["productId"], onDelete = ForeignKey.SET_NULL)
    ],
            indices = [Index("feiraId"), Index("productId")]
)
data class SaleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val productId: Long?,
    val feiraId: Long,
    val productName: String,
    val quantity: Int,
    val unitPriceCents: Long,
    val paymentMethod: PaymentMethod,
    val createdAt: Long,
    // --- v2 ---
    /** Desconto total (em centavos) dado nesta linha da venda. Total = unitPrice * quantity - discount. */
    val discountCents: Long = 0,
    /** Agrupa as linhas de uma mesma venda (carrinho). Nulo nas vendas antigas. */
    val cartId: String? = null
)
