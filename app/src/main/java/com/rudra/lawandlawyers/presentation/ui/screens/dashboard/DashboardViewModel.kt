package com.rudra.lawandlawyers.presentation.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rudra.lawandlawyers.data.repository.*
import com.rudra.lawandlawyers.domain.model.CaseProcedureStep
import com.rudra.lawandlawyers.domain.model.FollowUp
import com.rudra.lawandlawyers.domain.model.Hearing
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class DashboardState(
    val todayHearings: List<Hearing> = emptyList(),
    val pendingFollowUps: List<FollowUp> = emptyList(),
    val openCaseCount: Int = 0,
    val solvedThisMonth: Int = 0,
    val overdueSteps: List<CaseProcedureStep> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val hearingRepository: HearingRepository,
    private val followUpRepository: FollowUpRepository,
    private val caseRepository: CaseRepository,
    private val caseProcedureStepRepository: CaseProcedureStepRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    init {
        loadDashboard()
    }

    fun refresh() = loadDashboard()

    private fun loadDashboard() {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.timeInMillis

        val startOfMonth = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        viewModelScope.launch {
            combine(
                hearingRepository.getTodayHearingsFlow(startOfDay, endOfDay),
                followUpRepository.getPendingFollowUps(),
                caseRepository.getOpenCaseCount(),
                caseRepository.getSolvedThisMonth(startOfMonth)
            ) { hearings, followUps, openCount, solvedCount ->
                _state.value = _state.value.copy(
                    todayHearings = hearings,
                    pendingFollowUps = followUps,
                    openCaseCount = openCount,
                    solvedThisMonth = solvedCount,
                    isLoading = false
                )
            }.collect()
        }

        viewModelScope.launch {
            val overdue = caseProcedureStepRepository.getAllOverdueSteps(System.currentTimeMillis())
            _state.value = _state.value.copy(overdueSteps = overdue)
        }
    }
}
