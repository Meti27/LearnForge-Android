package com.learnforge.android.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnforge.android.data.models.Session
import com.learnforge.android.data.repository.SessionRepository
import com.learnforge.android.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SessionDetailViewModel(
    private val repository: SessionRepository,
    private val sessionId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Session>>(UiState.Loading)
    val uiState: StateFlow<UiState<Session>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { repository.getSession(sessionId) }
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onFailure { _uiState.value = UiState.Error(it.message ?: "Failed to load session") }
        }
    }
}
