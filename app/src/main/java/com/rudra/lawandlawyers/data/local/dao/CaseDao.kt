package com.rudra.lawandlawyers.data.local.dao

import androidx.room.*
import com.rudra.lawandlawyers.data.local.entity.CaseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseDao {
    @Query("SELECT * FROM cases ORDER BY registrationDate DESC")
    fun getAllCases(): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE id = :id")
    suspend fun getCaseById(id: Long): CaseEntity?

    @Query("SELECT * FROM cases WHERE id = :id")
    fun getCaseByIdFlow(id: Long): Flow<CaseEntity?>

    @Query("SELECT * FROM cases WHERE status = :status ORDER BY registrationDate DESC")
    fun getCasesByStatus(status: String): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE clientName LIKE '%' || :query || '%' OR caseNumber LIKE '%' || :query || '%'")
    fun searchCases(query: String): Flow<List<CaseEntity>>

    @Query("SELECT COUNT(*) FROM cases WHERE status = 'OPEN' OR status = 'IN_PROGRESS'")
    fun getOpenCaseCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM cases WHERE status = 'SOLVED' AND registrationDate >= :startOfMonth")
    fun getSolvedThisMonth(startOfMonth: Long): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(case: CaseEntity): Long

    @Update
    suspend fun update(case: CaseEntity)

    @Delete
    suspend fun delete(case: CaseEntity)

    @Query("SELECT * FROM cases")
    suspend fun getAllCasesSync(): List<CaseEntity>

    @Query("DELETE FROM cases")
    suspend fun deleteAll()
}
