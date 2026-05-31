package com.rudra.lawandlawyers.data.local.dao

import androidx.room.*
import com.rudra.lawandlawyers.data.local.entity.FollowUpEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FollowUpDao {
    @Query("SELECT * FROM follow_ups WHERE caseId = :caseId ORDER BY dueDate ASC")
    fun getFollowUpsByCase(caseId: Long): Flow<List<FollowUpEntity>>

    @Query("SELECT * FROM follow_ups WHERE isCompleted = 0 ORDER BY dueDate ASC")
    fun getPendingFollowUps(): Flow<List<FollowUpEntity>>

    @Query("SELECT * FROM follow_ups WHERE id = :id")
    suspend fun getFollowUpById(id: Long): FollowUpEntity?

    @Query("SELECT * FROM follow_ups WHERE isCompleted = 0 AND dueDate < :now")
    suspend fun getOverdueFollowUps(now: Long): List<FollowUpEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(followUp: FollowUpEntity): Long

    @Update
    suspend fun update(followUp: FollowUpEntity)

    @Delete
    suspend fun delete(followUp: FollowUpEntity)

    @Query("SELECT * FROM follow_ups")
    suspend fun getAllFollowUpsSync(): List<FollowUpEntity>

    @Query("DELETE FROM follow_ups")
    suspend fun deleteAll()
}
