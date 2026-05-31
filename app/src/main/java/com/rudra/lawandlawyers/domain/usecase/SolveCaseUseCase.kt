package com.rudra.lawandlawyers.domain.usecase

import com.rudra.lawandlawyers.data.repository.CaseProcedureStepRepository
import com.rudra.lawandlawyers.data.repository.CaseRepository
import com.rudra.lawandlawyers.data.repository.HearingRepository
import com.rudra.lawandlawyers.domain.model.Case
import javax.inject.Inject

class SolveCaseUseCase @Inject constructor(
    private val caseRepository: CaseRepository,
    private val caseProcedureStepRepository: CaseProcedureStepRepository,
    private val hearingRepository: HearingRepository
) {
    suspend operator fun invoke(caseId: Long, force: Boolean = false): Result<Unit> {
        val case = caseRepository.getCaseById(caseId) ?: return Result.failure(Exception("Case not found"))

        if (!force) {
            val incompleteMandatory = caseProcedureStepRepository.getIncompleteMandatoryCount(caseId)
            if (incompleteMandatory > 0) {
                return Result.failure(Exception("Complete all mandatory steps first"))
            }
        }

        caseRepository.update(case.copy(status = "SOLVED"))
        return Result.success(Unit)
    }
}
