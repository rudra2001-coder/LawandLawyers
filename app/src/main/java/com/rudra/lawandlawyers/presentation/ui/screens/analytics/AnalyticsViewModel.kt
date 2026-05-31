package com.rudra.lawandlawyers.presentation.ui.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rudra.lawandlawyers.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.round

data class SectionStat(
    val sectionName: String,
    val totalCases: Int,
    val solvedCases: Int,
    val avgResolutionDays: Double
)

data class AnalyticsState(
    val totalCases: Int = 0,
    val openCases: Int = 0,
    val solvedCases: Int = 0,
    val inProgressCases: Int = 0,
    val totalHearings: Int = 0,
    val completedHearings: Int = 0,
    val pendingHearings: Int = 0,
    val totalFollowUps: Int = 0,
    val overdueFollowUps: Int = 0,
    val sectionStats: List<SectionStat> = emptyList(),
    val caseCompletionRate: Float = 0f,
    val hearingSuccessRate: Float = 0f,
    val isLoading: Boolean = true
)

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val caseRepository: CaseRepository,
    private val sectionRepository: SectionRepository,
    private val hearingRepository: HearingRepository,
    private val followUpRepository: FollowUpRepository,
    private val caseProcedureStepRepository: CaseProcedureStepRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AnalyticsState())
    val state: StateFlow<AnalyticsState> = _state.asStateFlow()

    init {
        loadAnalytics()
    }

    fun loadAnalytics() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val cases = caseRepository.getAllCases().first()
            val sections = sectionRepository.getAllSections().first()
            val hearingsList = hearingRepository.getAllHearings().first()
            val pendingFollowUps = followUpRepository.getPendingFollowUps().first()

            val totalCases = cases.size
            val openCases = cases.count { it.status == "OPEN" }
            val inProgressCases = cases.count { it.status == "IN_PROGRESS" }
            val solvedCases = cases.count { it.status == "SOLVED" }

            val totalHearings = hearingsList.size
            val completedHearings = hearingsList.count { it.isCompleted }
            val pendingHearings = totalHearings - completedHearings

            val totalFollowUps = pendingFollowUps.size
            val overdueFollowUps = pendingFollowUps.count { it.dueDate < System.currentTimeMillis() }

            val sectionStats = sections.map { section ->
                val sectionCases = cases.filter { it.sectionId == section.id }
                val solvedSectionCases = sectionCases.count { it.status == "SOLVED" }
                val avgDays = if (solvedSectionCases > 0) {
                    sectionCases.filter { it.status == "SOLVED" }
                        .mapNotNull { case ->
                            runCatching {
                                val steps = caseProcedureStepRepository.getStepsByCaseSync(case.id)
                                val lastCompleted = steps.filter { it.isCompleted }
                                    .maxOfOrNull { it.completedDate ?: 0L }
                                if (lastCompleted != null && lastCompleted > 0L)
                                    (lastCompleted - case.registrationDate).toDouble() / 86400000.0
                                else null
                            }.getOrNull()
                        }.filter { it > 0 }.let { dates ->
                            if (dates.isNotEmpty()) dates.average() else 0.0
                        }
                } else 0.0

                SectionStat(
                    sectionName = section.title,
                    totalCases = sectionCases.size,
                    solvedCases = solvedSectionCases,
                    avgResolutionDays = round(avgDays * 10.0) / 10.0
                )
            }

            _state.value = AnalyticsState(
                totalCases = totalCases,
                openCases = openCases,
                solvedCases = solvedCases,
                inProgressCases = inProgressCases,
                totalHearings = totalHearings,
                completedHearings = completedHearings,
                pendingHearings = pendingHearings,
                totalFollowUps = totalFollowUps,
                overdueFollowUps = overdueFollowUps,
                sectionStats = sectionStats.sortedByDescending { it.totalCases },
                caseCompletionRate = if (totalCases > 0) solvedCases.toFloat() / totalCases else 0f,
                hearingSuccessRate = if (totalHearings > 0) completedHearings.toFloat() / totalHearings else 0f,
                isLoading = false
            )
        }
    }
}
