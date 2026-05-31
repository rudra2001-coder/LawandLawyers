package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.domain.model.FollowUp
import kotlinx.coroutines.flow.Flow

interface FollowUpRepository {
    fun getFollowUpsByCase(caseId: Long): Flow<List<FollowUp>>
    fun getPendingFollowUps(): Flow<List<FollowUp>>
    suspend fun getFollowUpById(id: Long): FollowUp?
    suspend fun getOverdueFollowUps(now: Long): List<FollowUp>
    suspend fun insert(followUp: FollowUp): Long
    suspend fun update(followUp: FollowUp)
    suspend fun delete(followUp: FollowUp)
}
