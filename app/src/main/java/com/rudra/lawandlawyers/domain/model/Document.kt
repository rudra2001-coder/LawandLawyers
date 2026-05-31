package com.rudra.lawandlawyers.domain.model

data class Document(
    val id: Long = 0,
    val caseId: Long,
    val fileName: String,
    val filePath: String,
    val mimeType: String,
    val fileSize: Long,
    val createdAt: Long = System.currentTimeMillis()
)
