package com.rudra.lawandlawyers.data.local.dao

import androidx.room.*
import com.rudra.lawandlawyers.data.local.entity.SectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SectionDao {
    @Query("SELECT * FROM sections ORDER BY sectionNumber ASC")
    fun getAllSections(): Flow<List<SectionEntity>>

    @Query("SELECT * FROM sections WHERE id = :id")
    suspend fun getSectionById(id: Long): SectionEntity?

    @Query("SELECT * FROM sections WHERE groupId = :groupId")
    fun getSectionsByGroup(groupId: Long): Flow<List<SectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(section: SectionEntity): Long

    @Update
    suspend fun update(section: SectionEntity)

    @Delete
    suspend fun delete(section: SectionEntity)

    @Query("SELECT COUNT(*) FROM cases WHERE sectionId = :sectionId")
    suspend fun getCaseCount(sectionId: Long): Int

    @Query("SELECT * FROM sections")
    suspend fun getAllSectionsSync(): List<SectionEntity>

    @Query("DELETE FROM sections")
    suspend fun deleteAll()
}
