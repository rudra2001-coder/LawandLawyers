package com.rudra.lawandlawyers.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cases")
data class CaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseNumber: String,
    val clientName: String,
    val clientContact: String,
    val lossDate: Long,
    val description: String,
    val sectionId: Long,
    val status: String = "OPEN",
    val registrationDate: Long = System.currentTimeMillis()
)
