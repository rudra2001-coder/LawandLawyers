package com.rudra.lawandlawyers.domain.model

data class FollowUp(
    val id: Long = 0,
    val caseId: Long,
    val title: String,
    val dueDate: Long,
    val isCompleted: Boolean = false,
    val priority: Int = 1
)
