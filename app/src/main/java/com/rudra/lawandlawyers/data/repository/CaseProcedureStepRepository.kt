package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.domain.model.CaseProcedureStep
import kotlinx.coroutines.flow.Flow

interface CaseProcedureStepRepository {
    fun getStepsByCase(caseId: Long): Flow<List<CaseProcedureStep>>
    suspend fun getStepsByCaseSync(caseId: Long): List<CaseProcedureStep>
    suspend fun getStepById(id: Long): CaseProcedureStep?
    suspend fun insert(step: CaseProcedureStep): Long
    suspend fun insertAll(steps: List<CaseProcedureStep>)
    suspend fun update(step: CaseProcedureStep)
    suspend fun delete(step: CaseProcedureStep)
    suspend fun deleteByCase(caseId: Long)
    suspend fun getIncompleteMandatoryCount(caseId: Long): Int
    suspend fun getMandatoryCount(caseId: Long): Int
    suspend fun getOverdueCount(caseId: Long, now: Long): Int
    suspend fun getAllOverdueSteps(now: Long): List<CaseProcedureStep>
}
