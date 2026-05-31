package com.rudra.lawandlawyers.domain.model

data class Section(
    val id: Long = 0,
    val sectionNumber: String,
    val title: String,
    val details: String,
    val groupId: Long? = null
)
