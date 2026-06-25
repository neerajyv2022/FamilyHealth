package com.familyhealth.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.remote.api.FamilyHealthApi
import com.familyhealth.data.remote.dto.AcceptInviteRequest
import com.familyhealth.data.repository.UserPreferencesRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class JoinHouseholdUiState(
    val token: String = "",
    val displayName: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val preview: String? = null,
    val done: Boolean = false,
)

@HiltViewModel
class JoinHouseholdViewModel @Inject constructor(
    private val api: FamilyHealthApi,
    private val prefs: UserPreferencesRepository,
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val _state = MutableStateFlow(JoinHouseholdUiState())
    val state = _state.asStateFlow()

    fun onTokenChange(v: String) = _state.update { it.copy(token = v.trim(), error = null, preview = null) }
    fun onNameChange(v: String) = _state.update { it.copy(displayName = v, error = null) }

    fun preview() {
        val token = _state.value.token
        if (token.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val resp = api.validateInvite(token)
                if (resp.isSuccessful) {
                    val body = resp.body()!!
                    _state.update {
                        it.copy(
                            loading = false,
                            preview = "You've been invited to join ${body.householdName}",
                        )
                    }
                } else {
                    _state.update { it.copy(loading = false, error = "Invalid or expired invite code") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun accept() {
        val name = _state.value.displayName.trim()
        if (name.isBlank()) {
            _state.update { it.copy(error = "Please enter your name") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val resp = api.acceptInvite(
                    token = _state.value.token,
                    body = AcceptInviteRequest(displayName = name),
                )
                if (resp.isSuccessful) {
                    val body = resp.body()!!
                    prefs.userId = body.userId
                    prefs.householdId = body.householdId
                    prefs.householdType = body.householdType
                    _state.update { it.copy(loading = false, done = true) }
                } else {
                    _state.update { it.copy(loading = false, error = "Failed to join: ${resp.code()}") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }
}
