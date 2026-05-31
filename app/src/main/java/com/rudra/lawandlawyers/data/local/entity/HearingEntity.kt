package com.rudra.lawandlawyers.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hearings")
data class HearingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val date: Long,
    val time: String,
    val venue: String,
    val judgeName: String,
    val notes: String,
    val isCompleted: Boolean = false
)
