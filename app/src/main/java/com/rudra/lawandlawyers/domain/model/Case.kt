package com.rudra.lawandlawyers.domain.model

data class Case(
    val id: Long = 0,
    val caseNumber: String,
    val clientName: String,
    val clientContact: String,
    val lossDate: Long,
    val description: String,
    val sectionId: Long,
    val status: String = "OPEN",
    val registrationDate: Long = System.currentTimeMillis()
)
