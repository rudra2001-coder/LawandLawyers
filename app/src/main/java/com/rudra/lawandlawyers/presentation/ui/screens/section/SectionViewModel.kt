package com.rudra.lawandlawyers.presentation.ui.screens.section

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rudra.lawandlawyers.data.repository.GroupRepository
import com.rudra.lawandlawyers.data.repository.ProcedureRepository
import com.rudra.lawandlawyers.data.repository.SectionRepository
import com.rudra.lawandlawyers.domain.model.Group
import com.rudra.lawandlawyers.domain.model.Section
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SectionState(
    val sections: List<Section> = emptyList(),
    val groups: List<Group> = emptyList(),
    val currentSection: Section? = null,
    val isLoading: Boolean = true,
    val sectionCaseCount: Int = 0
)

@HiltViewModel
class SectionViewModel @Inject constructor(
    private val sectionRepository: SectionRepository,
    private val groupRepository: GroupRepository,
    private val procedureRepository: ProcedureRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SectionState())
    val state: StateFlow<SectionState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sectionRepository.getAllSections(),
                groupRepository.getAllGroups()
            ) { sections, groups ->
                _state.value = _state.value.copy(
                    sections = sections,
                    groups = groups,
                    isLoading = false
                )
            }.collect()
        }
    }

    fun loadSection(sectionId: Long) {
        viewModelScope.launch {
            val section = sectionRepository.getSectionById(sectionId)
            val caseCount = sectionRepository.getCaseCount(sectionId)
            _state.value = _state.value.copy(currentSection = section, sectionCaseCount = caseCount)
        }
    }

    fun saveSection(id: Long, sectionNumber: String, title: String, details: String, groupId: Long?) {
        viewModelScope.launch {
            if (id == 0L) {
                sectionRepository.insert(Section(sectionNumber = sectionNumber, title = title, details = details, groupId = groupId))
            } else {
                sectionRepository.update(Section(id = id, sectionNumber = sectionNumber, title = title, details = details, groupId = groupId))
            }
        }
    }

    fun deleteSection(section: Section) {
        viewModelScope.launch {
            sectionRepository.delete(section)
        }
    }

    fun getNextSectionNumber(): String {
        val maxNum = _state.value.sections.maxOfOrNull {
            it.sectionNumber.removePrefix("SEC-").toIntOrNull() ?: 0
        } ?: 0
        return "SEC-${(maxNum + 1).toString().padStart(3, '0')}"
    }
}
