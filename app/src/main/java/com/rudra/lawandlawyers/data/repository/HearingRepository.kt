package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.domain.model.Hearing
import kotlinx.coroutines.flow.Flow

interface HearingRepository {
    fun getHearingsByCase(caseId: Long): Flow<List<Hearing>>
    fun getAllHearings(): Flow<List<Hearing>>
    suspend fun getHearingById(id: Long): Hearing?
    suspend fun getTodayHearings(startOfDay: Long, endOfDay: Long): List<Hearing>
    fun getTodayHearingsFlow(startOfDay: Long, endOfDay: Long): Flow<List<Hearing>>
    fun getHearingDays(): Flow<List<Long>>
    fun getHearingsInRange(start: Long, end: Long): Flow<List<Hearing>>
    suspend fun insert(hearing: Hearing): Long
    suspend fun update(hearing: Hearing)
    suspend fun delete(hearing: Hearing)
}
