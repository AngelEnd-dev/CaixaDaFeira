package com.example.caixadafeirinha.data.repository

import com.example.caixadafeirinha.data.local.AppDatabse
import com.example.caixadafeirinha.data.mapper.toDomain
import com.example.caixadafeirinha.data.mapper.toEntity
import com.example.caixadafeirinha.domain.model.Feira
import com.example.caixadafeirinha.domain.repository.FeiraRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.collections.map

class FeiraRepositoryImpl @Inject constructor(
    db: AppDatabse
): FeiraRepository{
    private val dao = db.feiraDao()

    override fun observeAll() = dao.observeAll().map {l -> l.map {
        it.toDomain()
    }}

    override fun observeById(id: Long) = dao.onserveById(id).map{
        it?.toDomain()
    }

    override suspend fun save(feira: Feira): Long {
        val rowId = dao.upsert(feira.toEntity())
        return if (feira.id != 0L) feira.id else rowId
    }

    override suspend fun delete(id: Long) =
        dao.delete(id)

}
