package com.rudra.lawandlawyers.domain.model

data class Group(
    val id: Long = 0,
    val name: String,
    val defaultProcedureId: Long? = null
)
