package com.learnforge.android.ui

/**
 * Generic screen state used by every ViewModel. Exposed as a StateFlow so
 * Composables can render Loading / Success / Error exhaustively.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
