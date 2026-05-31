package com.rudra.lawandlawyers.presentation.ui.screens.cases

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rudra.lawandlawyers.AuditLogger
import com.rudra.lawandlawyers.DocumentManager
import com.rudra.lawandlawyers.data.repository.*
import com.rudra.lawandlawyers.domain.model.*
import com.rudra.lawandlawyers.domain.usecase.GenerateCasePdfUseCase
import com.rudra.lawandlawyers.domain.usecase.RegisterCaseUseCase
import com.rudra.lawandlawyers.domain.usecase.SolveCaseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class CaseDetailState(
    val case: Case? = null,
    val sectionName: String = "",
    val procedureSteps: List<CaseProcedureStep> = emptyList(),
    val hearings: List<Hearing> = emptyList(),
    val followUps: List<FollowUp> = emptyList(),
    val documents: List<Document> = emptyList(),
    val auditLogs: List<AuditLog> = emptyList(),
    val showAuditLog: Boolean = false,
    val isLoading: Boolean = true,
    val isRegistering: Boolean = false,
    val registrationResult: Long? = null,
    val error: String? = null,
    val pdfFile: File? = null
)

@HiltViewModel
class CaseDetailViewModel @Inject constructor(
    private val caseRepository: CaseRepository,
    private val sectionRepository: SectionRepository,
    private val caseProcedureStepRepository: CaseProcedureStepRepository,
    private val hearingRepository: HearingRepository,
    private val followUpRepository: FollowUpRepository,
    private val documentRepository: DocumentRepository,
    private val auditLogRepository: AuditLogRepository,
    private val auditLogger: AuditLogger,
    private val registerCaseUseCase: RegisterCaseUseCase,
    private val solveCaseUseCase: SolveCaseUseCase,
    private val generateCasePdfUseCase: GenerateCasePdfUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CaseDetailState())
    val state: StateFlow<CaseDetailState> = _state.asStateFlow()

    private var currentCaseId: Long? = null

    fun loadCase(caseId: Long) {
        currentCaseId = caseId
        viewModelScope.launch {
            val caseFlow = caseRepository.getCaseByIdFlow(caseId)
            val stepsFlow = caseProcedureStepRepository.getStepsByCase(caseId)
            val hearingsFlow = hearingRepository.getHearingsByCase(caseId)
            val followUpsFlow = followUpRepository.getFollowUpsByCase(caseId)
            val documentsFlow = documentRepository.getDocumentsByCase(caseId)
            val auditLogsFlow = auditLogRepository.getAuditLogsByCase(caseId)

            combine(
                combine(stepsFlow, hearingsFlow, followUpsFlow, documentsFlow, auditLogsFlow) { a, b, c, d, e ->
                    CombinedData(a, b, c, d, e)
                },
                caseFlow
            ) { (steps, hearings, followUps, documents, auditLogs), case ->
                val sectionName = if (case != null) {
                    sectionRepository.getSectionById(case.sectionId)?.title ?: ""
                } else ""
                _state.value = _state.value.copy(
                    case = case,
                    sectionName = sectionName,
                    procedureSteps = steps,
                    hearings = hearings,
                    followUps = followUps,
                    documents = documents,
                    auditLogs = auditLogs,
                    isLoading = false
                )
            }.collect()
        }
    }

    private data class CombinedData(
        val steps: List<CaseProcedureStep>,
        val hearings: List<Hearing>,
        val followUps: List<FollowUp>,
        val documents: List<Document>,
        val auditLogs: List<AuditLog>
    )

    fun toggleShowAuditLog() {
        _state.value = _state.value.copy(showAuditLog = !_state.value.showAuditLog)
    }

    fun toggleStep(stepId: Long) {
        viewModelScope.launch {
            val step = caseProcedureStepRepository.getStepById(stepId) ?: return@launch
            val newCompleted = !step.isCompleted
            caseProcedureStepRepository.update(
                step.copy(
                    isCompleted = newCompleted,
                    completedDate = if (newCompleted) System.currentTimeMillis() else null
                )
            )
            val caseId = currentCaseId ?: return@launch
            auditLogger.logStepToggled(caseId, stepId, step.stepTitle, newCompleted)
        }
    }

    fun addCustomStep(title: String, description: String, isMandatory: Boolean, estimatedDays: Int?) {
        val caseId = currentCaseId ?: return
        viewModelScope.launch {
            val currentSteps = caseProcedureStepRepository.getStepsByCaseSync(caseId)
            val maxOrder = currentSteps.maxOfOrNull { it.orderIndex } ?: -1
            caseProcedureStepRepository.insert(
                CaseProcedureStep(
                    caseId = caseId,
                    stepTitle = title,
                    stepDescription = description,
                    orderIndex = maxOrder + 1,
                    isMandatory = isMandatory,
                    dueDate = estimatedDays?.let { System.currentTimeMillis() + (it * 86400000L) }
                )
            )
            auditLogger.logStepAdded(caseId, title)
        }
    }

    fun addHearing(date: Long, time: String, venue: String, judgeName: String, notes: String) {
        val caseId = currentCaseId ?: return
        viewModelScope.launch {
            val hearingId = hearingRepository.insert(
                Hearing(
                    caseId = caseId,
                    date = date,
                    time = time,
                    venue = venue,
                    judgeName = judgeName,
                    notes = notes
                )
            )
            val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                .format(Date(date))
            auditLogger.logHearingAdded(caseId, hearingId, venue, dateStr)
        }
    }

    fun markHearingCompleted(hearingId: Long) {
        viewModelScope.launch {
            val hearing = hearingRepository.getHearingById(hearingId) ?: return@launch
            hearingRepository.update(hearing.copy(isCompleted = true))
            val caseId = currentCaseId ?: return@launch
            auditLogger.logHearingCompleted(caseId, hearingId, hearing.venue)
        }
    }

    fun addFollowUp(title: String, dueDate: Long, priority: Int) {
        val caseId = currentCaseId ?: return
        viewModelScope.launch {
            val followUpId = followUpRepository.insert(
                FollowUp(
                    caseId = caseId,
                    title = title,
                    dueDate = dueDate,
                    priority = priority
                )
            )
            auditLogger.logFollowUpAdded(caseId, followUpId, title)
        }
    }

    fun addDocument(context: Context, uri: Uri, fileName: String, mimeType: String) {
        val caseId = currentCaseId ?: return
        viewModelScope.launch {
            try {
                val manager = DocumentManager(context)
                val file = manager.copyToInternalStorage(uri, fileName, mimeType)
                if (file != null) {
                    val docId = documentRepository.insert(
                        Document(
                            caseId = caseId,
                            fileName = fileName,
                            filePath = file.absolutePath,
                            mimeType = mimeType,
                            fileSize = file.length()
                        )
                    )
                    auditLogger.logDocumentAdded(caseId, docId, fileName)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Failed to attach file: ${e.message}")
            }
        }
    }

    fun deleteDocument(context: Context, doc: Document) {
        viewModelScope.launch {
            DocumentManager(context).deleteDocumentFile(doc.filePath)
            documentRepository.delete(doc)
            val caseId = currentCaseId ?: return@launch
            auditLogger.logDocumentDeleted(caseId, doc.fileName)
        }
    }

    fun openDocument(context: Context, doc: Document) {
        val file = DocumentManager(context).getFileForDocument(doc.filePath) ?: return
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, doc.mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(intent)
        }
    }

    fun solveCase(force: Boolean = false) {
        val caseId = currentCaseId ?: return
        viewModelScope.launch {
            val case = caseRepository.getCaseById(caseId)
            val oldStatus = case?.status ?: ""
            val result = solveCaseUseCase(caseId, force)
            if (result.isSuccess) {
                auditLogger.logCaseSolved(caseId, force)
            } else {
                _state.value = _state.value.copy(error = result.exceptionOrNull()?.message)
            }
        }
    }

    fun registerCase(
        clientName: String,
        clientContact: String,
        lossDate: Long,
        description: String,
        sectionId: Long
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isRegistering = true)
            try {
                val caseId = registerCaseUseCase(clientName, clientContact, lossDate, description, sectionId)
                _state.value = _state.value.copy(isRegistering = false, registrationResult = caseId)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isRegistering = false, error = e.message)
            }
        }
    }

    fun exportPdf(context: Context) {
        val caseId = currentCaseId ?: return
        viewModelScope.launch {
            try {
                val file = generateCasePdfUseCase(context, caseId)
                _state.value = _state.value.copy(pdfFile = file)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun clearPdfFile() {
        _state.value = _state.value.copy(pdfFile = null)
    }
}
