package com.rudra.lawandlawyers.data.local.dao

import androidx.room.*
import com.rudra.lawandlawyers.data.local.entity.DocumentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents WHERE caseId = :caseId ORDER BY createdAt DESC")
    fun getDocumentsByCase(caseId: Long): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE caseId = :caseId ORDER BY createdAt DESC")
    suspend fun getDocumentsByCaseSync(caseId: Long): List<DocumentEntity>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun getDocumentById(id: Long): DocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(document: DocumentEntity): Long

    @Delete
    suspend fun delete(document: DocumentEntity)

    @Query("DELETE FROM documents WHERE caseId = :caseId")
    suspend fun deleteByCase(caseId: Long)

    @Query("SELECT * FROM documents")
    suspend fun getAllDocumentsSync(): List<DocumentEntity>

    @Query("DELETE FROM documents")
    suspend fun deleteAll()
}
