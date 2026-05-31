package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.data.local.dao.HearingDao
import com.rudra.lawandlawyers.data.local.entity.HearingEntity
import com.rudra.lawandlawyers.domain.model.Hearing
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HearingRepositoryImpl @Inject constructor(
    private val dao: HearingDao
) : HearingRepository {

    private fun HearingEntity.toDomain() = Hearing(id, caseId, date, time, venue, judgeName, notes, isCompleted)
    private fun Hearing.toEntity() = HearingEntity(id, caseId, date, time, venue, judgeName, notes, isCompleted)

    override fun getHearingsByCase(caseId: Long): Flow<List<Hearing>> =
        dao.getHearingsByCase(caseId).map { list -> list.map { it.toDomain() } }

    override fun getAllHearings(): Flow<List<Hearing>> =
        dao.getAllHearings().map { list -> list.map { it.toDomain() } }

    override suspend fun getHearingById(id: Long): Hearing? =
        dao.getHearingById(id)?.toDomain()

    override suspend fun getTodayHearings(startOfDay: Long, endOfDay: Long): List<Hearing> =
        dao.getTodayHearings(startOfDay, endOfDay).map { it.toDomain() }

    override fun getTodayHearingsFlow(startOfDay: Long, endOfDay: Long): Flow<List<Hearing>> =
        dao.getTodayHearingsFlow(startOfDay, endOfDay).map { list -> list.map { it.toDomain() } }

    override fun getHearingDays(): Flow<List<Long>> = dao.getHearingDays()

    override fun getHearingsInRange(start: Long, end: Long): Flow<List<Hearing>> =
        dao.getHearingsInRange(start, end).map { list -> list.map { it.toDomain() } }

    override suspend fun insert(hearing: Hearing): Long = dao.insert(hearing.toEntity())

    override suspend fun update(hearing: Hearing) = dao.update(hearing.toEntity())

    override suspend fun delete(hearing: Hearing) = dao.delete(hearing.toEntity())
}
