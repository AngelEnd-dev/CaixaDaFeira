package com.example.caixadafeirinha.data.repository

import androidx.room.withTransaction
import com.example.caixadafeirinha.data.local.AppDatabse
import com.example.caixadafeirinha.data.local.entity.SaleEntity
import com.example.caixadafeirinha.data.mapper.toDomain
import com.example.caixadafeirinha.domain.enumClass.PaymentMethod
import com.example.caixadafeirinha.domain.model.InsufficientStockException
import com.example.caixadafeirinha.domain.model.InvalidDataException
import com.example.caixadafeirinha.domain.model.Sale
import com.example.caixadafeirinha.domain.repository.SaleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SaleRepositoryImpl @Inject constructor(
    private val db: AppDatabse
): SaleRepository{

    private val saleDao = db.SaleDao()
    private val productDao = db.ProductDao()

    override fun observeByFeira(feiraId: Long) =
        saleDao.observeByFeira(feiraId).map { l -> l.map { it.toDomain() } }

    override suspend fun registerSale(
        productId: Long,
        quantity: Int,
        unitPriceCents: Long,
        paymentMethod: PaymentMethod
    ): Result<Unit>  = runCatching {
        db.withTransaction {
            val product = productDao.getById(productId)?: throw InvalidDataException("Produto não encontrado")
            if(productDao.decreaseStock(productId, quantity) == 0)
                throw InsufficientStockException()
            saleDao.insert(
                SaleEntity(
                    feiraId = product.feiraId, productId = productId,
                    productName = product.name, quantity = quantity,
                    unitPriceCents = unitPriceCents, paymentMethod = paymentMethod,
                    createdAt = System.currentTimeMillis()
                )
            )
            Unit
        }
    }

    override suspend fun undoSale(saleId: Long) {
        db.withTransaction {
            val sale = saleDao.getById(saleId)?: return@withTransaction
            sale.productId?.let { productDao.increaseStock(it, sale.quantity)
            }
            saleDao.delete(saleId)
        }
    }
}
