package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.data.local.dao.FollowUpDao
import com.rudra.lawandlawyers.data.local.entity.FollowUpEntity
import com.rudra.lawandlawyers.domain.model.FollowUp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FollowUpRepositoryImpl @Inject constructor(
    private val dao: FollowUpDao
) : FollowUpRepository {

    private fun FollowUpEntity.toDomain() = FollowUp(id, caseId, title, dueDate, isCompleted, priority)
    private fun FollowUp.toEntity() = FollowUpEntity(id, caseId, title, dueDate, isCompleted, priority)

    override fun getFollowUpsByCase(caseId: Long): Flow<List<FollowUp>> =
        dao.getFollowUpsByCase(caseId).map { list -> list.map { it.toDomain() } }

    override fun getPendingFollowUps(): Flow<List<FollowUp>> =
        dao.getPendingFollowUps().map { list -> list.map { it.toDomain() } }

    override suspend fun getFollowUpById(id: Long): FollowUp? =
        dao.getFollowUpById(id)?.toDomain()

    override suspend fun getOverdueFollowUps(now: Long): List<FollowUp> =
        dao.getOverdueFollowUps(now).map { it.toDomain() }

    override suspend fun insert(followUp: FollowUp): Long = dao.insert(followUp.toEntity())

    override suspend fun update(followUp: FollowUp) = dao.update(followUp.toEntity())

    override suspend fun delete(followUp: FollowUp) = dao.delete(followUp.toEntity())
}
