package com.rudra.lawandlawyers.data.local.dao

import androidx.room.*
import com.rudra.lawandlawyers.data.local.entity.HearingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HearingDao {
    @Query("SELECT * FROM hearings WHERE caseId = :caseId ORDER BY date ASC")
    fun getHearingsByCase(caseId: Long): Flow<List<HearingEntity>>

    @Query("SELECT * FROM hearings ORDER BY date ASC")
    fun getAllHearings(): Flow<List<HearingEntity>>

    @Query("SELECT * FROM hearings WHERE id = :id")
    suspend fun getHearingById(id: Long): HearingEntity?

    @Query("SELECT * FROM hearings WHERE date >= :startOfDay AND date < :endOfDay AND isCompleted = 0")
    suspend fun getTodayHearings(startOfDay: Long, endOfDay: Long): List<HearingEntity>

    @Query("SELECT * FROM hearings WHERE date >= :startOfDay AND date < :endOfDay AND isCompleted = 0")
    fun getTodayHearingsFlow(startOfDay: Long, endOfDay: Long): Flow<List<HearingEntity>>

    @Query("SELECT DISTINCT date / 86400000 AS day FROM hearings WHERE isCompleted = 0")
    fun getHearingDays(): Flow<List<Long>>

    @Query("SELECT * FROM hearings WHERE date >= :start AND date < :end AND isCompleted = 0 ORDER BY date ASC")
    fun getHearingsInRange(start: Long, end: Long): Flow<List<HearingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(hearing: HearingEntity): Long

    @Update
    suspend fun update(hearing: HearingEntity)

    @Delete
    suspend fun delete(hearing: HearingEntity)

    @Query("SELECT * FROM hearings")
    suspend fun getAllHearingsSync(): List<HearingEntity>

    @Query("DELETE FROM hearings")
    suspend fun deleteAll()
}
