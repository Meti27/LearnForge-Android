package com.learnforge.android.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A study session synced from the LearnForge Chrome extension.
 *
 * Top-level columns are snake_case in Postgres (mapped with @SerialName).
 * The JSONB columns (quiz, flashcards, quiz_results, cards_reviewed) are
 * returned by supabase-kt as native JSON and decoded directly into these typed
 * classes. The keys *inside* the JSONB are camelCase (takenAt, cardIdx), so the
 * nested classes use those names verbatim.
 */
@Serializable
data class Session(
    val id: String,
    @SerialName("user_id") val userId: String? = null,
    val title: String = "",
    val url: String = "",
    val domain: String = "",
    val deck: String = "LearnForge",
    val timestamp: Long = 0L,
    val quiz: List<QuizQuestion> = emptyList(),
    val flashcards: List<Flashcard> = emptyList(),
    @SerialName("quiz_results") val quizResults: QuizResults? = null,
    @SerialName("cards_reviewed") val cardsReviewed: List<CardReview> = emptyList(),
    @SerialName("added_to_anki") val addedToAnki: Int = 0,
    @SerialName("synced_at") val syncedAt: String? = null,
)

@Serializable
data class QuizQuestion(
    val question: String = "",
    val options: List<String> = emptyList(),
    val correct: Int = 0,
)

@Serializable
data class Flashcard(
    val front: String = "",
    val back: String = "",
)

@Serializable
data class QuizResults(
    val completed: Boolean = false,
    val correct: Int = 0,
    val total: Int = 0,
    val takenAt: Long = 0L,
)

@Serializable
data class CardReview(
    val cardIdx: Int = 0,
    val rating: String = "good", // "again" | "hard" | "good" | "easy"
    val at: Long = 0L,
)
