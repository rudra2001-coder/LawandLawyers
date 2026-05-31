package com.rudra.lawandlawyers.presentation.ui.screens.hearing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rudra.lawandlawyers.data.repository.CaseRepository
import com.rudra.lawandlawyers.data.repository.HearingRepository
import com.rudra.lawandlawyers.domain.model.Hearing
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class HearingState(
    val hearings: List<Hearing> = emptyList(),
    val hearingDays: Set<Long> = emptySet(),
    val selectedDate: Long? = null,
    val selectedDateHearings: List<Hearing> = emptyList(),
    val isLoading: Boolean = true,
    val currentHearing: Hearing? = null
)

@HiltViewModel
class HearingViewModel @Inject constructor(
    private val hearingRepository: HearingRepository,
    private val caseRepository: CaseRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HearingState())
    val state: StateFlow<HearingState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                hearingRepository.getAllHearings(),
                hearingRepository.getHearingDays()
            ) { hearings, days ->
                _state.value = _state.value.copy(
                    hearings = hearings,
                    hearingDays = days.toSet(),
                    isLoading = false
                )
            }.collect()
        }
    }

    fun selectDate(dateMillis: Long) {
        val calendar = Calendar.getInstance().apply { timeInMillis = dateMillis }
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val end = calendar.timeInMillis

        viewModelScope.launch {
            hearingRepository.getHearingsInRange(start, end).collect { hearings ->
                _state.value = _state.value.copy(
                    selectedDate = dateMillis,
                    selectedDateHearings = hearings
                )
            }
        }
    }

    fun addHearing(
        caseId: Long,
        date: Long,
        time: String,
        venue: String,
        judgeName: String,
        notes: String
    ) {
        viewModelScope.launch {
            hearingRepository.insert(
                Hearing(
                    caseId = caseId,
                    date = date,
                    time = time,
                    venue = venue,
                    judgeName = judgeName,
                    notes = notes
                )
            )
        }
    }

    fun loadHearing(hearingId: Long) {
        viewModelScope.launch {
            val hearing = hearingRepository.getHearingById(hearingId)
            _state.value = _state.value.copy(currentHearing = hearing)
        }
    }

    fun markHearingCompleted(hearingId: Long) {
        viewModelScope.launch {
            val hearing = hearingRepository.getHearingById(hearingId) ?: return@launch
            hearingRepository.update(hearing.copy(isCompleted = true))
        }
    }

    fun deleteHearing(hearingId: Long) {
        viewModelScope.launch {
            val hearing = hearingRepository.getHearingById(hearingId) ?: return@launch
            hearingRepository.delete(hearing)
        }
    }
}
