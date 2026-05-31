package com.rudra.lawandlawyers

import com.rudra.lawandlawyers.data.repository.AuditLogRepository
import com.rudra.lawandlawyers.domain.model.AuditLog
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuditLogger @Inject constructor(
    private val auditLogRepository: AuditLogRepository
) {
    suspend fun log(
        caseId: Long,
        action: String,
        entityType: String,
        entityId: Long,
        description: String,
        oldValue: String? = null,
        newValue: String? = null
    ) {
        auditLogRepository.insert(
            AuditLog(
                caseId = caseId,
                action = action,
                entityType = entityType,
                entityId = entityId,
                description = description,
                oldValue = oldValue,
                newValue = newValue
            )
        )
    }

    suspend fun logCaseStatus(caseId: Long, oldStatus: String, newStatus: String) {
        log(
            caseId = caseId,
            action = "STATUS_CHANGE",
            entityType = "CASE",
            entityId = caseId,
            description = "Status changed from $oldStatus to $newStatus",
            oldValue = oldStatus,
            newValue = newStatus
        )
    }

    suspend fun logStepToggled(caseId: Long, stepId: Long, stepTitle: String, completed: Boolean) {
        log(
            caseId = caseId,
            action = if (completed) "STEP_CHECKED" else "STEP_UNCHECKED",
            entityType = "CASE_PROCEDURE_STEP",
            entityId = stepId,
            description = "${if (completed) "Completed" else "Unchecked"} step: $stepTitle"
        )
    }

    suspend fun logStepAdded(caseId: Long, stepTitle: String) {
        log(
            caseId = caseId,
            action = "STEP_ADDED",
            entityType = "CASE_PROCEDURE_STEP",
            entityId = 0,
            description = "Added custom step: $stepTitle"
        )
    }

    suspend fun logHearingAdded(caseId: Long, hearingId: Long, venue: String, date: String) {
        log(
            caseId = caseId,
            action = "HEARING_ADDED",
            entityType = "HEARING",
            entityId = hearingId,
            description = "Added hearing at $venue on $date"
        )
    }

    suspend fun logHearingCompleted(caseId: Long, hearingId: Long, venue: String) {
        log(
            caseId = caseId,
            action = "HEARING_COMPLETED",
            entityType = "HEARING",
            entityId = hearingId,
            description = "Marked hearing at $venue as completed"
        )
    }

    suspend fun logFollowUpAdded(caseId: Long, followUpId: Long, title: String) {
        log(
            caseId = caseId,
            action = "FOLLOWUP_ADDED",
            entityType = "FOLLOW_UP",
            entityId = followUpId,
            description = "Added follow-up: $title"
        )
    }

    suspend fun logDocumentAdded(caseId: Long, documentId: Long, fileName: String) {
        log(
            caseId = caseId,
            action = "DOCUMENT_ADDED",
            entityType = "DOCUMENT",
            entityId = documentId,
            description = "Attached document: $fileName"
        )
    }

    suspend fun logDocumentDeleted(caseId: Long, fileName: String) {
        log(
            caseId = caseId,
            action = "DOCUMENT_DELETED",
            entityType = "DOCUMENT",
            entityId = 0,
            description = "Removed document: $fileName"
        )
    }

    suspend fun logCaseSolved(caseId: Long, forced: Boolean) {
        log(
            caseId = caseId,
            action = "CASE_SOLVED",
            entityType = "CASE",
            entityId = caseId,
            description = if (forced) "Case marked as solved (manual override)" else "Case marked as solved"
        )
    }
}
