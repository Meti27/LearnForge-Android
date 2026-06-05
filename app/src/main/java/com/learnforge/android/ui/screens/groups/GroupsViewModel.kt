package com.learnforge.android.ui.screens.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnforge.android.data.models.StudyGroup
import com.learnforge.android.data.repository.GroupRepository
import com.learnforge.android.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GroupsViewModel(
    private val repository: GroupRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<StudyGroup>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<StudyGroup>>> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { repository.getMyGroups() }
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onFailure { _uiState.value = UiState.Error(it.message ?: "Failed to load groups") }
        }
    }

    fun createGroup(name: String, description: String?, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            runCatching { repository.createGroup(name.trim(), description?.trim()?.ifBlank { null }) }
                .onSuccess { load(); onSuccess() }
                .onFailure { onError(it.message ?: "Failed to create group") }
        }
    }

    fun joinGroup(code: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            runCatching { repository.joinGroupByCode(code) }
                .onSuccess { load(); onSuccess() }
                .onFailure { onError(it.message ?: "Invalid invite code") }
        }
    }
}
