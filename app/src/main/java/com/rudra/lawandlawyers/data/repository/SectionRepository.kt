package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.data.local.entity.SectionEntity
import com.rudra.lawandlawyers.domain.model.Section
import kotlinx.coroutines.flow.Flow

interface SectionRepository {
    fun getAllSections(): Flow<List<Section>>
    suspend fun getSectionById(id: Long): Section?
    fun getSectionsByGroup(groupId: Long): Flow<List<Section>>
    suspend fun insert(section: Section): Long
    suspend fun update(section: Section)
    suspend fun delete(section: Section)
    suspend fun getCaseCount(sectionId: Long): Int
}
