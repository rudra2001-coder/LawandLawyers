package com.rudra.lawandlawyers.data.local.dao

import androidx.room.*
import com.rudra.lawandlawyers.data.local.entity.AuditLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs WHERE caseId = :caseId ORDER BY timestamp DESC")
    fun getAuditLogsByCase(caseId: Long): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs WHERE caseId = :caseId ORDER BY timestamp DESC")
    suspend fun getAuditLogsByCaseSync(caseId: Long): List<AuditLogEntity>

    @Insert
    suspend fun insert(log: AuditLogEntity): Long

    @Query("SELECT * FROM audit_logs")
    suspend fun getAllSync(): List<AuditLogEntity>

    @Query("DELETE FROM audit_logs")
    suspend fun deleteAll()
}
