package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.data.local.dao.ProcedureDao
import com.rudra.lawandlawyers.data.local.entity.ProcedureEntity
import com.rudra.lawandlawyers.domain.model.Procedure
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProcedureRepositoryImpl @Inject constructor(
    private val dao: ProcedureDao
) : ProcedureRepository {

    private fun ProcedureEntity.toDomain() = Procedure(id, name, ownerType, ownerId)
    private fun Procedure.toEntity() = ProcedureEntity(id, name, ownerType, ownerId)

    override suspend fun getProcedure(ownerType: String, ownerId: Long): Procedure? =
        dao.getProcedure(ownerType, ownerId)?.toDomain()

    override suspend fun getProcedureById(id: Long): Procedure? =
        dao.getProcedureById(id)?.toDomain()

    override fun getProcedureByIdFlow(id: Long): Flow<Procedure?> =
        dao.getProcedureByIdFlow(id).map { it?.toDomain() }

    override suspend fun insert(procedure: Procedure): Long = dao.insert(procedure.toEntity())

    override suspend fun update(procedure: Procedure) = dao.update(procedure.toEntity())

    override suspend fun delete(procedure: Procedure) = dao.delete(procedure.toEntity())

    override suspend fun deleteByOwner(ownerType: String, ownerId: Long) =
        dao.deleteByOwner(ownerType, ownerId)
}
