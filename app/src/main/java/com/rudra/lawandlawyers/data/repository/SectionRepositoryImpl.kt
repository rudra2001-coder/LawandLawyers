package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.data.local.dao.SectionDao
import com.rudra.lawandlawyers.data.local.entity.SectionEntity
import com.rudra.lawandlawyers.domain.model.Section
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SectionRepositoryImpl @Inject constructor(
    private val dao: SectionDao
) : SectionRepository {

    private fun SectionEntity.toDomain() = Section(id, sectionNumber, title, details, groupId)
    private fun Section.toEntity() = SectionEntity(id, sectionNumber, title, details, groupId)

    override fun getAllSections(): Flow<List<Section>> =
        dao.getAllSections().map { list -> list.map { it.toDomain() } }

    override suspend fun getSectionById(id: Long): Section? =
        dao.getSectionById(id)?.toDomain()

    override fun getSectionsByGroup(groupId: Long): Flow<List<Section>> =
        dao.getSectionsByGroup(groupId).map { list -> list.map { it.toDomain() } }

    override suspend fun insert(section: Section): Long = dao.insert(section.toEntity())

    override suspend fun update(section: Section) = dao.update(section.toEntity())

    override suspend fun delete(section: Section) = dao.delete(section.toEntity())

    override suspend fun getCaseCount(sectionId: Long): Int = dao.getCaseCount(sectionId)
}
