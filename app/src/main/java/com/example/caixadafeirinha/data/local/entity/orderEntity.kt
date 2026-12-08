package com.example.caixadafeirinha.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.example.caixadafeirinha.domain.enumClass.OrderOrigin
import com.example.caixadafeirinha.domain.enumClass.OrderStatus

/** Encomenda: um cliente, de onde ele é, quando vai pagar e os itens pedidos. */
@Entity(
    tableName = "orders",
    foreignKeys = [ForeignKey(
        entity = FeiraEntity::class, parentColumns = ["id"],
        childColumns = ["feiraId"], onDelete = ForeignKey.SET_NULL
    )],
    indices = [Index("feiraId")]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val feiraId: Long? = null,
    val customerName: String,
    val origin: OrderOrigin,
    /** Detalhe da origem, ex.: nome da escola ou do bazar. */
    val originDetail: String = "",
    /** Data combinada para o pagamento. */
    val payDate: Long? = null,
    val status: OrderStatus = OrderStatus.PENDING,
    val notes: String = "",
    val createdAt: Long,
    val soldAt: Long? = null
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class, parentColumns = ["id"],
            childColumns = ["orderId"], onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class, parentColumns = ["id"],
            childColumns = ["productId"], onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("orderId"), Index("productId")]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val orderId: Long,
    val productId: Long? = null,
    val productName: String,
    val quantity: Int,
    val unitPriceCents: Long
)

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val items: List<OrderItemEntity>
)
