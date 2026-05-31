package com.rudra.lawandlawyers.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "case_procedure_steps")
data class CaseProcedureStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val stepTitle: String,
    val stepDescription: String,
    val orderIndex: Int,
    val isMandatory: Boolean,
    val isCompleted: Boolean = false,
    val completedDate: Long? = null,
    val dueDate: Long? = null
)
