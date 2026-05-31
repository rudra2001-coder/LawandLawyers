package com.rudra.lawandlawyers.data.repository

import com.rudra.lawandlawyers.domain.model.Procedure
import kotlinx.coroutines.flow.Flow

interface ProcedureRepository {
    suspend fun getProcedure(ownerType: String, ownerId: Long): Procedure?
    suspend fun getProcedureById(id: Long): Procedure?
    fun getProcedureByIdFlow(id: Long): Flow<Procedure?>
    suspend fun insert(procedure: Procedure): Long
    suspend fun update(procedure: Procedure)
    suspend fun delete(procedure: Procedure)
    suspend fun deleteByOwner(ownerType: String, ownerId: Long)
}
