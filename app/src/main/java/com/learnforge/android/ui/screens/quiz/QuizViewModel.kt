package com.learnforge.android.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnforge.android.data.models.QuizQuestion
import com.learnforge.android.data.models.QuizResults
import com.learnforge.android.data.repository.SessionRepository
import com.learnforge.android.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Active quiz state. [answers] holds the selected option index per question, or -1. */
data class QuizContent(
    val questions: List<QuizQuestion>,
    val current: Int = 0,
    val answers: List<Int> = List(questions.size) { -1 },
    val finished: Boolean = false,
    val saving: Boolean = false,
) {
    val total: Int get() = questions.size
    val correctCount: Int
        get() = questions.indices.count { answers[it] == questions[it].correct }
    val selectedForCurrent: Int get() = answers.getOrElse(current) { -1 }
    val isCurrentAnswered: Boolean get() = selectedForCurrent != -1
}

class QuizViewModel(
    private val repository: SessionRepository,
    private val sessionId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<QuizContent>>(UiState.Loading)
    val uiState: StateFlow<UiState<QuizContent>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { repository.getSession(sessionId) }
                .onSuccess { session ->
                    if (session.quiz.isEmpty()) {
                        _uiState.value = UiState.Error("This session has no quiz.")
                    } else {
                        _uiState.value = UiState.Success(QuizContent(questions = session.quiz))
                    }
                }
                .onFailure { _uiState.value = UiState.Error(it.message ?: "Failed to load quiz") }
        }
    }

    fun selectOption(optionIndex: Int) = updateContent { content ->
        if (content.isCurrentAnswered) return@updateContent content // lock after first pick
        val newAnswers = content.answers.toMutableList().also { it[content.current] = optionIndex }
        content.copy(answers = newAnswers)
    }

    fun next() = updateContent { c ->
        if (c.current < c.total - 1) c.copy(current = c.current + 1) else c
    }

    fun previous() = updateContent { c ->
        if (c.current > 0) c.copy(current = c.current - 1) else c
    }

    /** Marks the quiz finished and persists results. */
    fun finish() {
        val content = (_uiState.value as? UiState.Success)?.data ?: return
        updateContent { it.copy(finished = true, saving = true) }
        viewModelScope.launch {
            val results = QuizResults(
                completed = true,
                correct = content.correctCount,
                total = content.total,
                takenAt = System.currentTimeMillis(),
            )
            runCatching { repository.saveQuizResults(sessionId, results) }
            updateContent { it.copy(saving = false) }
        }
    }

    private inline fun updateContent(transform: (QuizContent) -> QuizContent) {
        _uiState.update { state ->
            if (state is UiState.Success) UiState.Success(transform(state.data)) else state
        }
    }
}
