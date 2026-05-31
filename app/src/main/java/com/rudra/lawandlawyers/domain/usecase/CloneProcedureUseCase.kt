package com.rudra.lawandlawyers.domain.usecase

import com.rudra.lawandlawyers.data.repository.ProcedureRepository
import com.rudra.lawandlawyers.data.repository.ProcedureStepRepository
import com.rudra.lawandlawyers.domain.model.ProcedureStep
import javax.inject.Inject

class CloneProcedureUseCase @Inject constructor(
    private val procedureRepository: ProcedureRepository,
    private val procedureStepRepository: ProcedureStepRepository
) {
    suspend operator fun invoke(sourceProcedureId: Long): List<ProcedureStep> {
        return procedureStepRepository.getStepsByProcedureSync(sourceProcedureId)
    }
}
