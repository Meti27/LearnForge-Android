package com.learnforge.android.ui.screens.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnforge.android.data.models.GroupDetail
import com.learnforge.android.data.models.LeaderboardEntry
import com.learnforge.android.data.models.Session
import com.learnforge.android.data.models.SharedSession
import com.learnforge.android.data.repository.GroupRepository
import com.learnforge.android.data.repository.SessionRepository
import com.learnforge.android.ui.UiState
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GroupDetailViewModel(
    private val groupRepo: GroupRepository,
    private val sessionRepo: SessionRepository,
    val groupId: String,
) : ViewModel() {

    private val _detailState = MutableStateFlow<UiState<GroupDetail>>(UiState.Loading)
    val detailState: StateFlow<UiState<GroupDetail>> = _detailState.asStateFlow()

    private val _sharedSessions = MutableStateFlow<UiState<List<SharedSession>>>(UiState.Loading)
    val sharedSessions: StateFlow<UiState<List<SharedSession>>> = _sharedSessions.asStateFlow()

    private val _leaderboard = MutableStateFlow<UiState<List<LeaderboardEntry>>>(UiState.Loading)
    val leaderboard: StateFlow<UiState<List<LeaderboardEntry>>> = _leaderboard.asStateFlow()

    // Loaded on demand when the share picker is opened
    private val _mySessions = MutableStateFlow<List<Session>>(emptyList())
    val mySessions: StateFlow<List<Session>> = _mySessions.asStateFlow()

    init {
        loadDetail()
        loadSharedSessions()
        loadLeaderboard()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            runCatching {
                val group = groupRepo.getGroup(groupId)
                val members = groupRepo.getGroupMembers(groupId)
                val userId = groupRepo.currentUserId() ?: ""
                GroupDetail(group, members, userId)
            }
                .onSuccess { _detailState.value = UiState.Success(it) }
                .onFailure { _detailState.value = UiState.Error(it.message ?: "Failed to load group") }
        }
    }

    private fun loadSharedSessions() {
        viewModelScope.launch {
            runCatching { groupRepo.getSharedSessions(groupId) }
                .onSuccess { _sharedSessions.value = UiState.Success(it) }
                .onFailure { _sharedSessions.value = UiState.Error(it.message ?: "Failed to load sessions") }
        }
    }

    private fun loadLeaderboard() {
        viewModelScope.launch {
            runCatching { groupRepo.getLeaderboard(groupId) }
                .onSuccess { _leaderboard.value = UiState.Success(it) }
                .onFailure { _leaderboard.value = UiState.Error(it.message ?: "Failed to load leaderboard") }
        }
    }

    /** Call when the share-session picker is about to open. */
    fun loadMySessions() {
        if (_mySessions.value.isNotEmpty()) return
        viewModelScope.launch {
            runCatching { sessionRepo.getSessions() }
                .onSuccess { _mySessions.value = it }
        }
    }

    fun shareSession(sessionId: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            runCatching { groupRepo.shareSession(groupId, sessionId) }
                .onSuccess { loadSharedSessions() }
                .onFailure { onError(it.message ?: "Failed to share session") }
        }
    }

    fun unshareSession(sharedId: String) {
        viewModelScope.launch {
            runCatching { groupRepo.unshareSession(sharedId) }
                .onSuccess { loadSharedSessions() }
        }
    }

    fun leaveGroup(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            runCatching { groupRepo.leaveGroup(groupId) }
                .onSuccess { onSuccess() }
                .onFailure { onError(it.message ?: "Failed to leave group") }
        }
    }

    fun refreshLeaderboard() { loadLeaderboard() }
}
