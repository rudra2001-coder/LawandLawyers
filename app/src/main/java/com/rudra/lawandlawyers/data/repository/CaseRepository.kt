package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.domain.model.Case
import kotlinx.coroutines.flow.Flow

interface CaseRepository {
    fun getAllCases(): Flow<List<Case>>
    suspend fun getCaseById(id: Long): Case?
    fun getCaseByIdFlow(id: Long): Flow<Case?>
    fun getCasesByStatus(status: String): Flow<List<Case>>
    fun searchCases(query: String): Flow<List<Case>>
    fun getOpenCaseCount(): Flow<Int>
    fun getSolvedThisMonth(startOfMonth: Long): Flow<Int>
    suspend fun insert(case: Case): Long
    suspend fun update(case: Case)
    suspend fun delete(case: Case)
}
