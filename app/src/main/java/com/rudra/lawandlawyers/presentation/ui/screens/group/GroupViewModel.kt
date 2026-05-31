package com.rudra.lawandlawyers.presentation.ui.screens.group

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rudra.lawandlawyers.data.repository.GroupRepository
import com.rudra.lawandlawyers.data.repository.ProcedureRepository
import com.rudra.lawandlawyers.data.repository.SectionRepository
import com.rudra.lawandlawyers.domain.model.Group
import com.rudra.lawandlawyers.domain.model.Procedure
import com.rudra.lawandlawyers.domain.model.Section
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GroupState(
    val groups: List<Group> = emptyList(),
    val currentGroup: Group? = null,
    val groupSections: List<Section> = emptyList(),
    val isLoading: Boolean = true,
    val availableProcedures: List<Procedure> = emptyList()
)

@HiltViewModel
class GroupViewModel @Inject constructor(
    private val groupRepository: GroupRepository,
    private val sectionRepository: SectionRepository,
    private val procedureRepository: ProcedureRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GroupState())
    val state: StateFlow<GroupState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            groupRepository.getAllGroups().collect { groups ->
                _state.value = _state.value.copy(groups = groups, isLoading = false)
            }
        }
    }

    fun loadGroup(groupId: Long) {
        viewModelScope.launch {
            val group = groupRepository.getGroupById(groupId)
            sectionRepository.getSectionsByGroup(groupId).collect { sections ->
                _state.value = _state.value.copy(currentGroup = group, groupSections = sections)
            }
        }
    }

    fun saveGroup(id: Long, name: String, defaultProcedureId: Long?) {
        viewModelScope.launch {
            if (id == 0L) {
                groupRepository.insert(Group(name = name, defaultProcedureId = defaultProcedureId))
            } else {
                groupRepository.update(Group(id = id, name = name, defaultProcedureId = defaultProcedureId))
            }
        }
    }

    fun deleteGroup(group: Group) {
        viewModelScope.launch {
            groupRepository.delete(group)
        }
    }
}
