package com.rudra.lawandlawyers.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sections")
data class SectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sectionNumber: String,
    val title: String,
    val details: String,
    val groupId: Long? = null
)
