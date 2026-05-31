package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.domain.model.Group
import kotlinx.coroutines.flow.Flow

interface GroupRepository {
    fun getAllGroups(): Flow<List<Group>>
    suspend fun getGroupById(id: Long): Group?
    suspend fun insert(group: Group): Long
    suspend fun update(group: Group)
    suspend fun delete(group: Group)
}
