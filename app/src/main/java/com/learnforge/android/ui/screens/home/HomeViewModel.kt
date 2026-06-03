package com.learnforge.android.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnforge.android.data.models.Session
import com.learnforge.android.data.repository.SessionRepository
import com.learnforge.android.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: SessionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Session>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Session>>> = _uiState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        load()
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { repository.getSessions() }
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onFailure { _uiState.value = UiState.Error(it.message ?: "Failed to load sessions") }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            runCatching { repository.getSessions() }
                .onSuccess { _uiState.value = UiState.Success(it) }
                .onFailure {
                    // Keep any already-loaded list; only surface error if we have none.
                    if (_uiState.value !is UiState.Success) {
                        _uiState.value = UiState.Error(it.message ?: "Failed to refresh")
                    }
                }
            _isRefreshing.value = false
        }
    }

    /** Filters the loaded sessions by title or domain (case-insensitive). */
    fun filter(sessions: List<Session>, q: String): List<Session> {
        if (q.isBlank()) return sessions
        val needle = q.trim().lowercase()
        return sessions.filter {
            it.title.lowercase().contains(needle) || it.domain.lowercase().contains(needle)
        }
    }

    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch {
            runCatching { repository.signOut() }
            onDone()
        }
    }
}
