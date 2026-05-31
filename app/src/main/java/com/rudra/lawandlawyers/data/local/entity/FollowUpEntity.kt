package com.rudra.lawandlawyers.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "follow_ups")
data class FollowUpEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val title: String,
    val dueDate: Long,
    val isCompleted: Boolean = false,
    val priority: Int = 1
)
