package com.learnforge.android.ui.screens.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnforge.android.data.models.CardReview
import com.learnforge.android.data.models.Flashcard
import com.learnforge.android.data.repository.SessionRepository
import com.learnforge.android.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewContent(
    val cards: List<Flashcard>,
    val current: Int = 0,
    val isFlipped: Boolean = false,
    val reviews: List<CardReview> = emptyList(),
    val finished: Boolean = false,
    val saving: Boolean = false,
) {
    val total: Int get() = cards.size
}

class FlashcardReviewViewModel(
    private val repository: SessionRepository,
    private val sessionId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<ReviewContent>>(UiState.Loading)
    val uiState: StateFlow<UiState<ReviewContent>> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            runCatching { repository.getSession(sessionId) }
                .onSuccess { session ->
                    if (session.flashcards.isEmpty()) {
                        _uiState.value = UiState.Error("This session has no flashcards.")
                    } else {
                        _uiState.value = UiState.Success(ReviewContent(cards = session.flashcards))
                    }
                }
                .onFailure { _uiState.value = UiState.Error(it.message ?: "Failed to load flashcards") }
        }
    }

    fun flip() = update { it.copy(isFlipped = !it.isFlipped) }

    /** Records a rating for the current card and advances (or finishes + saves). */
    fun rate(rating: String) {
        val content = (_uiState.value as? UiState.Success)?.data ?: return
        val review = CardReview(cardIdx = content.current, rating = rating, at = System.currentTimeMillis())
        val newReviews = content.reviews + review

        if (content.current < content.total - 1) {
            update { it.copy(current = it.current + 1, isFlipped = false, reviews = newReviews) }
        } else {
            update { it.copy(reviews = newReviews, finished = true, saving = true) }
            viewModelScope.launch {
                runCatching { repository.appendCardsReviewed(sessionId, newReviews) }
                update { it.copy(saving = false) }
            }
        }
    }

    private inline fun update(transform: (ReviewContent) -> ReviewContent) {
        _uiState.update { state ->
            if (state is UiState.Success) UiState.Success(transform(state.data)) else state
        }
    }
}
