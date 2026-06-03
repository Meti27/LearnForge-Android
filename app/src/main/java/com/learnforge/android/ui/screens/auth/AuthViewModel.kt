package com.learnforge.android.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnforge.android.data.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthMode { SIGN_IN, SIGN_UP }

data class AuthState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val info: String? = null,
    val authenticated: Boolean = false,
)

class AuthViewModel(
    private val repository: SessionRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, error = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, error = null) }
    fun onConfirmChange(value: String) = _state.update { it.copy(confirmPassword = value, error = null) }

    fun signInWithGoogle() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                repository.signInWithGoogle()
                // Browser opened — session arrives via deep link. NavGraph observes
                // sessionStatus and navigates to Home when it becomes Authenticated.
                _state.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Google sign-in failed") }
            }
        }
    }

    fun toggleMode() = _state.update {
        it.copy(
            mode = if (it.mode == AuthMode.SIGN_IN) AuthMode.SIGN_UP else AuthMode.SIGN_IN,
            error = null,
            info = null,
            confirmPassword = "",
        )
    }

    fun submit() {
        val current = _state.value
        val validationError = validate(current)
        if (validationError != null) {
            _state.update { it.copy(error = validationError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, info = null) }
            try {
                if (current.mode == AuthMode.SIGN_IN) {
                    repository.signIn(current.email.trim(), current.password)
                    _state.update { it.copy(isLoading = false, authenticated = true) }
                } else {
                    repository.signUp(current.email.trim(), current.password)
                    // If email confirmation is required, no session is created yet.
                    val signedIn = runCatching { repository.hasActiveSession() }.getOrDefault(false)
                    if (signedIn) {
                        _state.update { it.copy(isLoading = false, authenticated = true) }
                    } else {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                mode = AuthMode.SIGN_IN,
                                password = "",
                                confirmPassword = "",
                                info = "Account created. Please sign in.",
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Authentication failed") }
            }
        }
    }

    private fun validate(s: AuthState): String? = when {
        s.email.isBlank() -> "Email is required"
        s.password.isBlank() -> "Password is required"
        s.mode == AuthMode.SIGN_UP && s.password.length < 6 -> "Password must be at least 6 characters"
        s.mode == AuthMode.SIGN_UP && s.password != s.confirmPassword -> "Passwords do not match"
        else -> null
    }
}
