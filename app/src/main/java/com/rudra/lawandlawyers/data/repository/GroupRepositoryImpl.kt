package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.data.local.dao.GroupDao
import com.rudra.lawandlawyers.data.local.entity.GroupEntity
import com.rudra.lawandlawyers.domain.model.Group
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupRepositoryImpl @Inject constructor(
    private val dao: GroupDao
) : GroupRepository {

    private fun GroupEntity.toDomain() = Group(id, name, defaultProcedureId)
    private fun Group.toEntity() = GroupEntity(id, name, defaultProcedureId)

    override fun getAllGroups(): Flow<List<Group>> =
        dao.getAllGroups().map { list -> list.map { it.toDomain() } }

    override suspend fun getGroupById(id: Long): Group? =
        dao.getGroupById(id)?.toDomain()

    override suspend fun insert(group: Group): Long = dao.insert(group.toEntity())

    override suspend fun update(group: Group) = dao.update(group.toEntity())

    override suspend fun delete(group: Group) = dao.delete(group.toEntity())
}
