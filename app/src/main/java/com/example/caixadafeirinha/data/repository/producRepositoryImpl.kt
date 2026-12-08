package com.example.caixadafeirinha.data.repository

import com.example.caixadafeirinha.data.local.AppDatabse
import com.example.caixadafeirinha.data.mapper.toDomain
import com.example.caixadafeirinha.data.mapper.toEntity
import com.example.caixadafeirinha.domain.model.Product
import com.example.caixadafeirinha.domain.repository.ImageStorage
import com.example.caixadafeirinha.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ProducRepositoryImpl @Inject constructor(
    db: AppDatabse,
    private val imageStorage: ImageStorage
): ProductRepository {

    private val dao = db.ProductDao()
    override fun observeByFeira(feiraId: Long): Flow<List<Product>> =
        dao.observeByFeira(feiraId).map{ l -> l.map {
            it.toDomain()
        }
    }
    override suspend fun getById(id: Long) =
        dao.getById(id)?.toDomain()

    override suspend fun save(product: Product): Long {
        if(product.id != 0L){
            val old = dao.getById(product.id)?.imagePath
            if(old != null && old != product.imagePath)
                imageStorage.delete(old)
        }
        val rowId = dao.upsert(product.toEntity())
        return if(product.id != 0L) product.id else rowId
    }

    override suspend fun delete(id: Long) {
       dao.getById(id)?.imagePath?.let { imageStorage.delete(it) }
        dao.delete(id)
    }

    override suspend fun addStock(id: Long, quantity: Int) =
        dao.increaseStock(id, quantity)
}

