package com.rudra.lawandlawyers.domain.model

data class Procedure(
    val id: Long = 0,
    val name: String,
    val ownerType: String,
    val ownerId: Long
)
