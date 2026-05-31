package com.rudra.lawandlawyers.domain.usecase

import com.rudra.lawandlawyers.domain.model.ProcedureStep
import javax.inject.Inject

class CalculateStepDueDatesUseCase @Inject constructor() {
    operator fun invoke(steps: List<ProcedureStep>, registrationDate: Long): List<Pair<ProcedureStep, Long?>> {
        return steps.map { step ->
            step to (step.estimatedDays?.let { registrationDate + (it * 86400000L) })
        }
    }
}
