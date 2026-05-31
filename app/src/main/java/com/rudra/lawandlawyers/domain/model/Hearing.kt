package com.rudra.lawandlawyers.domain.model

data class Hearing(
    val id: Long = 0,
    val caseId: Long,
    val date: Long,
    val time: String,
    val venue: String,
    val judgeName: String,
    val notes: String,
    val isCompleted: Boolean = false
)
