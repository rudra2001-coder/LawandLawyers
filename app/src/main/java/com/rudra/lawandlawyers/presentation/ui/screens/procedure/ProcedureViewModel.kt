package com.rudra.lawandlawyers.presentation.ui.screens.procedure

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rudra.lawandlawyers.data.repository.ProcedureRepository
import com.rudra.lawandlawyers.data.repository.ProcedureStepRepository
import com.rudra.lawandlawyers.domain.model.Procedure
import com.rudra.lawandlawyers.domain.model.ProcedureStep
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProcedureState(
    val procedure: Procedure? = null,
    val steps: List<ProcedureStep> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class ProcedureViewModel @Inject constructor(
    private val procedureRepository: ProcedureRepository,
    private val procedureStepRepository: ProcedureStepRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProcedureState())
    val state: StateFlow<ProcedureState> = _state.asStateFlow()

    private var currentProcedureId: Long? = null

    fun loadProcedure(ownerType: String, ownerId: Long) {
        viewModelScope.launch {
            val existing = procedureRepository.getProcedure(ownerType, ownerId)
            if (existing != null) {
                currentProcedureId = existing.id
                _state.value = _state.value.copy(procedure = existing, isLoading = false)
                procedureStepRepository.getStepsByProcedure(existing.id).collect { steps ->
                    _state.value = _state.value.copy(steps = steps)
                }
            } else {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    fun addStep(title: String, description: String, isMandatory: Boolean, estimatedDays: Int?) {
        viewModelScope.launch {
            val procId = currentProcedureId
            if (procId == null) return@launch
            val maxOrder = _state.value.steps.maxOfOrNull { it.orderIndex } ?: -1
            procedureStepRepository.insert(
                ProcedureStep(
                    procedureId = procId,
                    orderIndex = maxOrder + 1,
                    title = title,
                    description = description,
                    isMandatory = isMandatory,
                    estimatedDays = estimatedDays
                )
            )
        }
    }

    fun updateStep(step: ProcedureStep) {
        viewModelScope.launch {
            procedureStepRepository.update(step)
        }
    }

    fun deleteStep(step: ProcedureStep) {
        viewModelScope.launch {
            procedureStepRepository.delete(step)
        }
    }

    fun reorderSteps(fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            val mutableSteps = _state.value.steps.toMutableList()
            val item = mutableSteps.removeAt(fromIndex)
            mutableSteps.add(toIndex, item)
            mutableSteps.forEachIndexed { index, step ->
                procedureStepRepository.update(step.copy(orderIndex = index))
            }
        }
    }

    fun saveProcedure(name: String, ownerType: String, ownerId: Long) {
        viewModelScope.launch {
            val existing = procedureRepository.getProcedure(ownerType, ownerId)
            if (existing != null) {
                procedureRepository.update(existing.copy(name = name))
                currentProcedureId = existing.id
            } else {
                val id = procedureRepository.insert(Procedure(name = name, ownerType = ownerType, ownerId = ownerId))
                currentProcedureId = id
                _state.value = _state.value.copy(
                    procedure = Procedure(id = id, name = name, ownerType = ownerType, ownerId = ownerId)
                )
            }
        }
    }
}
