package com.rudra.lawandlawyers.domain.model

data class ProcedureStep(
    val id: Long = 0,
    val procedureId: Long,
    val orderIndex: Int,
    val title: String,
    val description: String,
    val isMandatory: Boolean = false,
    val estimatedDays: Int? = null
)
