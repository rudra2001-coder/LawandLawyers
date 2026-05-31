package com.rudra.lawandlawyers.domain.usecase

import com.rudra.lawandlawyers.data.repository.*
import com.rudra.lawandlawyers.domain.model.*
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class RegisterCaseUseCase @Inject constructor(
    private val caseRepository: CaseRepository,
    private val caseProcedureStepRepository: CaseProcedureStepRepository,
    private val procedureRepository: ProcedureRepository,
    private val procedureStepRepository: ProcedureStepRepository,
    private val sectionRepository: SectionRepository,
    private val groupRepository: GroupRepository
) {
    suspend operator fun invoke(
        clientName: String,
        clientContact: String,
        lossDate: Long,
        description: String,
        sectionId: Long
    ): Long {
        val section = sectionRepository.getSectionById(sectionId) ?: throw Exception("Section not found")
        val caseNumber = generateCaseNumber()
        val registrationDate = System.currentTimeMillis()

        val caseId = caseRepository.insert(
            Case(
                caseNumber = caseNumber,
                clientName = clientName,
                clientContact = clientContact,
                lossDate = lossDate,
                description = description,
                sectionId = sectionId,
                status = "OPEN",
                registrationDate = registrationDate
            )
        )

        var procedure = procedureRepository.getProcedure("SECTION", sectionId)
        if (procedure == null && section.groupId != null) {
            val group = groupRepository.getGroupById(section.groupId)
            if (group?.defaultProcedureId != null) {
                procedure = procedureRepository.getProcedureById(group.defaultProcedureId!!)
            }
        }

        if (procedure != null) {
            val steps = procedureStepRepository.getStepsByProcedureSync(procedure.id)
            val caseSteps = steps.map { step ->
                CaseProcedureStep(
                    caseId = caseId,
                    stepTitle = step.title,
                    stepDescription = step.description,
                    orderIndex = step.orderIndex,
                    isMandatory = step.isMandatory,
                    dueDate = step.estimatedDays?.let { registrationDate + (it * 86400000L) }
                )
            }
            caseProcedureStepRepository.insertAll(caseSteps)
        }

        return caseId
    }

    private suspend fun generateCaseNumber(): String {
        val cases = caseRepository.getAllCases().first()
        val maxNum = cases.maxOfOrNull {
            it.caseNumber.removePrefix("CASE-").toIntOrNull() ?: 0
        } ?: 0
        return "CASE-${(maxNum + 1001).toString().padStart(4, '0')}"
    }
}
