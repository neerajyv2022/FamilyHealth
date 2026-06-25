package com.familyhealth.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.remote.api.FamilyHealthApi
import com.familyhealth.data.remote.dto.CreateInviteRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InviteUiState(
    val inviteeName: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val generatedToken: String? = null,
    val expiresAt: String? = null,
)

@HiltViewModel
class InviteViewModel @Inject constructor(
    private val api: FamilyHealthApi,
) : ViewModel() {

    private val _state = MutableStateFlow(InviteUiState())
    val state = _state.asStateFlow()

    fun onNameChange(v: String) = _state.update { it.copy(inviteeName = v) }

    fun generate() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, generatedToken = null) }
            try {
                val name = _state.value.inviteeName.trim().ifBlank { null }
                val resp = api.createInvite(CreateInviteRequest(inviteeName = name))
                if (resp.isSuccessful) {
                    val body = resp.body()!!
                    _state.update {
                        it.copy(loading = false, generatedToken = body.token, expiresAt = body.expiresAt)
                    }
                } else {
                    _state.update { it.copy(loading = false, error = "Failed to create invite: ${resp.code()}") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }
}
