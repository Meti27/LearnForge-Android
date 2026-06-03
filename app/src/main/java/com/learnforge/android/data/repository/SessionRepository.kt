package com.learnforge.android.data.repository

import com.learnforge.android.data.SupabaseProvider
import com.learnforge.android.data.models.CardReview
import com.learnforge.android.data.models.QuizResults
import com.learnforge.android.data.models.Session
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

/**
 * The ONLY place Supabase queries live. ViewModels and Composables never touch
 * the client directly. All calls are suspending and throw on failure; callers
 * wrap them in try/catch and surface errors through UiState.
 */
class SessionRepository(
    private val client: SupabaseClient = SupabaseProvider.client,
) {

    private val table = "sessions"

    // ---- Auth ----------------------------------------------------------------

    /** Waits for the persisted session to load, then reports whether one exists. */
    suspend fun hasActiveSession(): Boolean {
        client.auth.awaitInitialization()
        return client.auth.currentSessionOrNull() != null
    }

    suspend fun signIn(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signUp(email: String, password: String) {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun signOut() {
        client.auth.signOut()
    }

    /**
     * Opens the system browser / Chrome Custom Tab for Google OAuth. Returns
     * immediately — the session arrives asynchronously via the deep link callback
     * handled in MainActivity. Observe [io.github.jan.supabase.auth.Auth.sessionStatus]
     * to react when authentication completes.
     */
    suspend fun signInWithGoogle() {
        client.auth.signInWith(Google)
    }

    // ---- Sessions ------------------------------------------------------------

    /** All of the current user's sessions, newest first. RLS scopes the rows. */
    suspend fun getSessions(): List<Session> =
        client.from(table)
            .select {
                order("timestamp", Order.DESCENDING)
            }
            .decodeList()

    suspend fun getSession(id: String): Session =
        client.from(table)
            .select {
                filter { eq("id", id) }
            }
            .decodeSingle()

    /** PATCH quiz_results after a quiz is finished. */
    suspend fun saveQuizResults(id: String, results: QuizResults) {
        client.from(table).update(
            update = { set("quiz_results", results) },
        ) {
            filter { eq("id", id) }
        }
    }

    /**
     * Append a batch of card reviews to cards_reviewed. JSONB has no atomic
     * array-append over the REST API, so this is a read-modify-write of the
     * whole array.
     */
    suspend fun appendCardsReviewed(id: String, newReviews: List<CardReview>) {
        val current = getSession(id)
        val merged = current.cardsReviewed + newReviews
        client.from(table).update(
            update = { set("cards_reviewed", merged) },
        ) {
            filter { eq("id", id) }
        }
    }
}
