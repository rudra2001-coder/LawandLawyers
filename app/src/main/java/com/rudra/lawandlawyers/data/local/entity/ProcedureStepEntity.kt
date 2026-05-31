package com.rudra.lawandlawyers.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "procedure_steps")
data class ProcedureStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val procedureId: Long,
    val orderIndex: Int,
    val title: String,
    val description: String,
    val isMandatory: Boolean = false,
    val estimatedDays: Int? = null
)
