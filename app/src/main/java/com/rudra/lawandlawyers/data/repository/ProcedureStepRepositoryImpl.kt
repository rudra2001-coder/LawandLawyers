package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.data.local.dao.ProcedureStepDao
import com.rudra.lawandlawyers.data.local.entity.ProcedureStepEntity
import com.rudra.lawandlawyers.domain.model.ProcedureStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProcedureStepRepositoryImpl @Inject constructor(
    private val dao: ProcedureStepDao
) : ProcedureStepRepository {

    private fun ProcedureStepEntity.toDomain() = ProcedureStep(id, procedureId, orderIndex, title, description, isMandatory, estimatedDays)
    private fun ProcedureStep.toEntity() = ProcedureStepEntity(id, procedureId, orderIndex, title, description, isMandatory, estimatedDays)

    override fun getStepsByProcedure(procedureId: Long): Flow<List<ProcedureStep>> =
        dao.getStepsByProcedure(procedureId).map { list -> list.map { it.toDomain() } }

    override suspend fun getStepsByProcedureSync(procedureId: Long): List<ProcedureStep> =
        dao.getStepsByProcedureSync(procedureId).map { it.toDomain() }

    override suspend fun insert(step: ProcedureStep): Long = dao.insert(step.toEntity())

    override suspend fun insertAll(steps: List<ProcedureStep>) =
        dao.insertAll(steps.map { it.toEntity() })

    override suspend fun update(step: ProcedureStep) = dao.update(step.toEntity())

    override suspend fun delete(step: ProcedureStep) = dao.delete(step.toEntity())

    override suspend fun deleteByProcedure(procedureId: Long) =
        dao.deleteByProcedure(procedureId)
}
