package com.rudra.lawandlawyers.domain.model

data class CaseProcedureStep(
    val id: Long = 0,
    val caseId: Long,
    val stepTitle: String,
    val stepDescription: String,
    val orderIndex: Int,
    val isMandatory: Boolean,
    val isCompleted: Boolean = false,
    val completedDate: Long? = null,
    val dueDate: Long? = null
)
