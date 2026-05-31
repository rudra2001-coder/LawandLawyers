package com.rudra.lawandlawyers.data.local.dao

import androidx.room.*
import com.rudra.lawandlawyers.data.local.entity.CaseProcedureStepEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseProcedureStepDao {
    @Query("SELECT * FROM case_procedure_steps WHERE caseId = :caseId ORDER BY orderIndex ASC")
    fun getStepsByCase(caseId: Long): Flow<List<CaseProcedureStepEntity>>

    @Query("SELECT * FROM case_procedure_steps WHERE caseId = :caseId ORDER BY orderIndex ASC")
    suspend fun getStepsByCaseSync(caseId: Long): List<CaseProcedureStepEntity>

    @Query("SELECT * FROM case_procedure_steps WHERE id = :id")
    suspend fun getStepById(id: Long): CaseProcedureStepEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(step: CaseProcedureStepEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(steps: List<CaseProcedureStepEntity>)

    @Update
    suspend fun update(step: CaseProcedureStepEntity)

    @Delete
    suspend fun delete(step: CaseProcedureStepEntity)

    @Query("DELETE FROM case_procedure_steps WHERE caseId = :caseId")
    suspend fun deleteByCase(caseId: Long)

    @Query("SELECT COUNT(*) FROM case_procedure_steps WHERE caseId = :caseId AND isCompleted = 0 AND isMandatory = 1")
    suspend fun getIncompleteMandatoryCount(caseId: Long): Int

    @Query("SELECT COUNT(*) FROM case_procedure_steps WHERE caseId = :caseId AND isMandatory = 1")
    suspend fun getMandatoryCount(caseId: Long): Int

    @Query("SELECT COUNT(*) FROM case_procedure_steps WHERE caseId = :caseId AND isCompleted = 0 AND dueDate IS NOT NULL AND dueDate < :now")
    suspend fun getOverdueCount(caseId: Long, now: Long): Int

    @Query("SELECT * FROM case_procedure_steps WHERE isCompleted = 0 AND dueDate IS NOT NULL AND dueDate < :now")
    suspend fun getAllOverdueSteps(now: Long): List<CaseProcedureStepEntity>

    @Query("SELECT * FROM case_procedure_steps")
    suspend fun getAllStepsSync(): List<CaseProcedureStepEntity>

    @Query("DELETE FROM case_procedure_steps")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllWithReplace(steps: List<CaseProcedureStepEntity>)
}
