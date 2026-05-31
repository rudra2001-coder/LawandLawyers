package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.data.local.dao.AuditLogDao
import com.rudra.lawandlawyers.data.local.entity.AuditLogEntity
import com.rudra.lawandlawyers.domain.model.AuditLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuditLogRepositoryImpl @Inject constructor(
    private val dao: AuditLogDao
) : AuditLogRepository {

    private fun AuditLogEntity.toDomain() = AuditLog(id, caseId, action, entityType, entityId, description, oldValue, newValue, timestamp)
    private fun AuditLog.toEntity() = AuditLogEntity(id, caseId, action, entityType, entityId, description, oldValue, newValue, timestamp)

    override fun getAuditLogsByCase(caseId: Long): Flow<List<AuditLog>> =
        dao.getAuditLogsByCase(caseId).map { list -> list.map { it.toDomain() } }

    override suspend fun getAuditLogsByCaseSync(caseId: Long): List<AuditLog> =
        dao.getAuditLogsByCaseSync(caseId).map { it.toDomain() }

    override suspend fun insert(log: AuditLog): Long = dao.insert(log.toEntity())

    override suspend fun getAllSync(): List<AuditLog> =
        dao.getAllSync().map { it.toDomain() }

    override suspend fun deleteAll() = dao.deleteAll()
}
