package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.data.local.dao.DocumentDao
import com.rudra.lawandlawyers.data.local.entity.DocumentEntity
import com.rudra.lawandlawyers.domain.model.Document
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentRepositoryImpl @Inject constructor(
    private val dao: DocumentDao
) : DocumentRepository {

    private fun DocumentEntity.toDomain() = Document(id, caseId, fileName, filePath, mimeType, fileSize, createdAt)
    private fun Document.toEntity() = DocumentEntity(id, caseId, fileName, filePath, mimeType, fileSize, createdAt)

    override fun getDocumentsByCase(caseId: Long): Flow<List<Document>> =
        dao.getDocumentsByCase(caseId).map { list -> list.map { it.toDomain() } }

    override suspend fun getDocumentsByCaseSync(caseId: Long): List<Document> =
        dao.getDocumentsByCaseSync(caseId).map { it.toDomain() }

    override suspend fun getDocumentById(id: Long): Document? =
        dao.getDocumentById(id)?.toDomain()

    override suspend fun insert(document: Document): Long = dao.insert(document.toEntity())

    override suspend fun delete(document: Document) = dao.delete(document.toEntity())

    override suspend fun deleteByCase(caseId: Long) = dao.deleteByCase(caseId)

    override suspend fun getAllDocumentsSync(): List<Document> =
        dao.getAllDocumentsSync().map { it.toDomain() }

    override suspend fun deleteAll() = dao.deleteAll()
}
