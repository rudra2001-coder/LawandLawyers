package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.domain.model.Document
import kotlinx.coroutines.flow.Flow

interface DocumentRepository {
    fun getDocumentsByCase(caseId: Long): Flow<List<Document>>
    suspend fun getDocumentsByCaseSync(caseId: Long): List<Document>
    suspend fun getDocumentById(id: Long): Document?
    suspend fun insert(document: Document): Long
    suspend fun delete(document: Document)
    suspend fun deleteByCase(caseId: Long)
    suspend fun getAllDocumentsSync(): List<Document>
    suspend fun deleteAll()
}
