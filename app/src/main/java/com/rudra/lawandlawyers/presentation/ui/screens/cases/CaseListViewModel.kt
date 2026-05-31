package com.rudra.lawandlawyers.presentation.ui.screens.cases

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rudra.lawandlawyers.data.repository.CaseRepository
import com.rudra.lawandlawyers.data.repository.SectionRepository
import com.rudra.lawandlawyers.domain.model.Case
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CaseListState(
    val cases: List<Case> = emptyList(),
    val sections: Map<Long, String> = emptyMap(),
    val searchQuery: String = "",
    val isLoading: Boolean = true
)

@HiltViewModel
class CaseListViewModel @Inject constructor(
    private val caseRepository: CaseRepository,
    private val sectionRepository: SectionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CaseListState())
    val state: StateFlow<CaseListState> = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        viewModelScope.launch {
            _searchQuery.debounce(300).collect { query ->
                if (query.isBlank()) {
                    caseRepository.getAllCases().collect { cases ->
                        _state.value = _state.value.copy(cases = cases, isLoading = false)
                    }
                } else {
                    caseRepository.searchCases(query).collect { cases ->
                        _state.value = _state.value.copy(cases = cases, isLoading = false)
                    }
                }
            }
        }

        viewModelScope.launch {
            sectionRepository.getAllSections().collect { sections ->
                _state.value = _state.value.copy(
                    sections = sections.associate { it.id to it.title }
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        _state.value = _state.value.copy(searchQuery = query)
    }

    fun refresh() {
        _state.value = _state.value.copy(isLoading = true)
        _searchQuery.value = _searchQuery.value
    }
}
