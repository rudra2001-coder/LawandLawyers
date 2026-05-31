package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.domain.model.ProcedureStep
import kotlinx.coroutines.flow.Flow

interface ProcedureStepRepository {
    fun getStepsByProcedure(procedureId: Long): Flow<List<ProcedureStep>>
    suspend fun getStepsByProcedureSync(procedureId: Long): List<ProcedureStep>
    suspend fun insert(step: ProcedureStep): Long
    suspend fun insertAll(steps: List<ProcedureStep>)
    suspend fun update(step: ProcedureStep)
    suspend fun delete(step: ProcedureStep)
    suspend fun deleteByProcedure(procedureId: Long)
}
