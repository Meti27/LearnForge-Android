package com.learnforge.android.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnforge.android.data.models.Session
import com.learnforge.android.data.repository.SessionRepository
import com.learnforge.android.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class StatsData(
    val totalSessions: Int,
    val totalFlashcards: Int,
    val accuracyPct: Int,
    val completedQuizzes: Int,
    val streak: Int,
    /** 30 booleans, oldest (29 days ago) first, today last. */
    val activity: List<Boolean>,
    val topDomains: List<Pair<String, Int>>,
)

private const val ACTIVITY_DAYS = 30

class StatsViewModel(
    private val repository: SessionRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<StatsData>>(UiState.Loading)
    val uiState: StateFlow<UiState<StatsData>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { repository.getSessions() }
                .onSuccess { _uiState.value = UiState.Success(compute(it)) }
                .onFailure { _uiState.value = UiState.Error(it.message ?: "Failed to load stats") }
        }
    }

    private fun compute(sessions: List<Session>): StatsData {
        val zone: ZoneId = ZoneId.systemDefault()
        val today = LocalDate.now(zone)

        val totalFlashcards = sessions.sumOf { it.flashcards.size }

        val completed = sessions.mapNotNull { it.quizResults }.filter { it.completed && it.total > 0 }
        val totalCorrect = completed.sumOf { it.correct }
        val totalQuestions = completed.sumOf { it.total }
        val accuracy = if (totalQuestions > 0) (totalCorrect * 100) / totalQuestions else 0

        val activeDates: Set<LocalDate> = sessions
            .map { Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate() }
            .toSet()

        return StatsData(
            totalSessions = sessions.size,
            totalFlashcards = totalFlashcards,
            accuracyPct = accuracy,
            completedQuizzes = completed.size,
            streak = computeStreak(activeDates, today),
            activity = (0 until ACTIVITY_DAYS).map { i ->
                today.minusDays((ACTIVITY_DAYS - 1 - i).toLong()) in activeDates
            },
            topDomains = sessions
                .filter { it.domain.isNotBlank() }
                .groupingBy { it.domain }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(3)
                .map { it.key to it.value },
        )
    }

    /** Consecutive days with activity ending today (with a one-day grace if today is empty). */
    private fun computeStreak(activeDates: Set<LocalDate>, today: LocalDate): Int {
        var cursor = if (today in activeDates) today else today.minusDays(1)
        var streak = 0
        while (cursor in activeDates) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
