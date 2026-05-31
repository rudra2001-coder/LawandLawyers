package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.data.local.dao.CaseDao
import com.rudra.lawandlawyers.data.local.entity.CaseEntity
import com.rudra.lawandlawyers.domain.model.Case
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CaseRepositoryImpl @Inject constructor(
    private val dao: CaseDao
) : CaseRepository {

    private fun CaseEntity.toDomain() = Case(id, caseNumber, clientName, clientContact, lossDate, description, sectionId, status, registrationDate)
    private fun Case.toEntity() = CaseEntity(id, caseNumber, clientName, clientContact, lossDate, description, sectionId, status, registrationDate)

    override fun getAllCases(): Flow<List<Case>> =
        dao.getAllCases().map { list -> list.map { it.toDomain() } }

    override suspend fun getCaseById(id: Long): Case? =
        dao.getCaseById(id)?.toDomain()

    override fun getCaseByIdFlow(id: Long): Flow<Case?> =
        dao.getCaseByIdFlow(id).map { it?.toDomain() }

    override fun getCasesByStatus(status: String): Flow<List<Case>> =
        dao.getCasesByStatus(status).map { list -> list.map { it.toDomain() } }

    override fun searchCases(query: String): Flow<List<Case>> =
        dao.searchCases(query).map { list -> list.map { it.toDomain() } }

    override fun getOpenCaseCount(): Flow<Int> = dao.getOpenCaseCount()

    override fun getSolvedThisMonth(startOfMonth: Long): Flow<Int> =
        dao.getSolvedThisMonth(startOfMonth)

    override suspend fun insert(case: Case): Long = dao.insert(case.toEntity())

    override suspend fun update(case: Case) = dao.update(case.toEntity())

    override suspend fun delete(case: Case) = dao.delete(case.toEntity())
}
