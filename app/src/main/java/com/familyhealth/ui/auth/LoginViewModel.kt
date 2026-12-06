package com.familyhealth.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.remote.api.FamilyHealthApi
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val passwordResetMessage: String? = null,
    val passwordResetLoading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
    val needsOnboarding: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val api: FamilyHealthApi,
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val _state = MutableStateFlow(LoginUiState())
    val state = _state.asStateFlow()

    init {
        if (auth.currentUser != null) _state.update { it.copy(loggedIn = true) }
    }

    fun onEmailChange(v: String) = _state.update { it.copy(email = v, error = null) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, error = null) }

    fun sendPasswordResetEmail() {
        val email = _state.value.email.trim()
        if (email.isBlank()) {
            _state.update { it.copy(error = "Enter your email address first.", passwordResetMessage = null) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(passwordResetLoading = true, error = null, passwordResetMessage = null) }
            try {
                auth.sendPasswordResetEmail(email).await()
                _state.update {
                    it.copy(passwordResetLoading = false, passwordResetMessage = "Password reset email sent.")
                }
            } catch (e: Exception) {
                _state.update { it.copy(passwordResetLoading = false, error = e.message) }
            }
        }
    }

    fun signIn() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                auth.signInWithEmailAndPassword(_state.value.email, _state.value.password).await()
                _state.update { it.copy(loading = false, loggedIn = true) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun register() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                auth.createUserWithEmailAndPassword(_state.value.email, _state.value.password).await()
                // Firebase account created — navigate to OnboardingScreen to collect name + mode
                _state.update { it.copy(loading = false, needsOnboarding = true) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }
}
