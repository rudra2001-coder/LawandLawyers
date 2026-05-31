package com.rudra.lawandlawyers.data.local.dao

import androidx.room.*
import com.rudra.lawandlawyers.data.local.entity.ProcedureEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProcedureDao {
    @Query("SELECT * FROM procedures WHERE ownerType = :ownerType AND ownerId = :ownerId")
    suspend fun getProcedure(ownerType: String, ownerId: Long): ProcedureEntity?

    @Query("SELECT * FROM procedures WHERE id = :id")
    suspend fun getProcedureById(id: Long): ProcedureEntity?

    @Query("SELECT * FROM procedures WHERE id = :id")
    fun getProcedureByIdFlow(id: Long): Flow<ProcedureEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(procedure: ProcedureEntity): Long

    @Update
    suspend fun update(procedure: ProcedureEntity)

    @Delete
    suspend fun delete(procedure: ProcedureEntity)

    @Query("DELETE FROM procedures WHERE ownerType = :ownerType AND ownerId = :ownerId")
    suspend fun deleteByOwner(ownerType: String, ownerId: Long)

    @Query("SELECT * FROM procedures")
    suspend fun getAllProceduresSync(): List<ProcedureEntity>

    @Query("DELETE FROM procedures")
    suspend fun deleteAll()
}
