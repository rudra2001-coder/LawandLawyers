package com.rudra.lawandlawyers.domain.model

data class AuditLog(
    val id: Long = 0,
    val caseId: Long,
    val action: String,
    val entityType: String,
    val entityId: Long,
    val description: String,
    val oldValue: String? = null,
    val newValue: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
