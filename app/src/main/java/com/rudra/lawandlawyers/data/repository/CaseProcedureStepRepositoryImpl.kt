package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.data.local.dao.CaseProcedureStepDao
import com.rudra.lawandlawyers.data.local.entity.CaseProcedureStepEntity
import com.rudra.lawandlawyers.domain.model.CaseProcedureStep
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CaseProcedureStepRepositoryImpl @Inject constructor(
    private val dao: CaseProcedureStepDao
) : CaseProcedureStepRepository {

    private fun CaseProcedureStepEntity.toDomain() = CaseProcedureStep(id, caseId, stepTitle, stepDescription, orderIndex, isMandatory, isCompleted, completedDate, dueDate)
    private fun CaseProcedureStep.toEntity() = CaseProcedureStepEntity(id, caseId, stepTitle, stepDescription, orderIndex, isMandatory, isCompleted, completedDate, dueDate)

    override fun getStepsByCase(caseId: Long): Flow<List<CaseProcedureStep>> =
        dao.getStepsByCase(caseId).map { list -> list.map { it.toDomain() } }

    override suspend fun getStepsByCaseSync(caseId: Long): List<CaseProcedureStep> =
        dao.getStepsByCaseSync(caseId).map { it.toDomain() }

    override suspend fun getStepById(id: Long): CaseProcedureStep? =
        dao.getStepById(id)?.toDomain()

    override suspend fun insert(step: CaseProcedureStep): Long = dao.insert(step.toEntity())

    override suspend fun insertAll(steps: List<CaseProcedureStep>) =
        dao.insertAll(steps.map { it.toEntity() })

    override suspend fun update(step: CaseProcedureStep) = dao.update(step.toEntity())

    override suspend fun delete(step: CaseProcedureStep) = dao.delete(step.toEntity())

    override suspend fun deleteByCase(caseId: Long) = dao.deleteByCase(caseId)

    override suspend fun getIncompleteMandatoryCount(caseId: Long): Int =
        dao.getIncompleteMandatoryCount(caseId)

    override suspend fun getMandatoryCount(caseId: Long): Int =
        dao.getMandatoryCount(caseId)

    override suspend fun getOverdueCount(caseId: Long, now: Long): Int =
        dao.getOverdueCount(caseId, now)

    override suspend fun getAllOverdueSteps(now: Long): List<CaseProcedureStep> =
        dao.getAllOverdueSteps(now).map { it.toDomain() }
}
