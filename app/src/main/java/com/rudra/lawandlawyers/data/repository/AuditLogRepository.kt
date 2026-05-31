package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.domain.model.AuditLog
import kotlinx.coroutines.flow.Flow

interface AuditLogRepository {
    fun getAuditLogsByCase(caseId: Long): Flow<List<AuditLog>>
    suspend fun getAuditLogsByCaseSync(caseId: Long): List<AuditLog>
    suspend fun insert(log: AuditLog): Long
    suspend fun getAllSync(): List<AuditLog>
    suspend fun deleteAll()
}
