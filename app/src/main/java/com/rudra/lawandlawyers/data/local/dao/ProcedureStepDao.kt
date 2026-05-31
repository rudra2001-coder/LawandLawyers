package com.rudra.lawandlawyers.data.local.dao

import androidx.room.*
import com.rudra.lawandlawyers.data.local.entity.ProcedureStepEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProcedureStepDao {
    @Query("SELECT * FROM procedure_steps WHERE procedureId = :procedureId ORDER BY orderIndex ASC")
    fun getStepsByProcedure(procedureId: Long): Flow<List<ProcedureStepEntity>>

    @Query("SELECT * FROM procedure_steps WHERE procedureId = :procedureId ORDER BY orderIndex ASC")
    suspend fun getStepsByProcedureSync(procedureId: Long): List<ProcedureStepEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(step: ProcedureStepEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(steps: List<ProcedureStepEntity>)

    @Update
    suspend fun update(step: ProcedureStepEntity)

    @Delete
    suspend fun delete(step: ProcedureStepEntity)

    @Query("DELETE FROM procedure_steps WHERE procedureId = :procedureId")
    suspend fun deleteByProcedure(procedureId: Long)

    @Query("SELECT * FROM procedure_steps")
    suspend fun getAllStepsSync(): List<ProcedureStepEntity>

    @Query("DELETE FROM procedure_steps")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllWithReplace(steps: List<ProcedureStepEntity>)
}
