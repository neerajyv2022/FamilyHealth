package com.familyhealth.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.remote.api.FamilyHealthApi
import com.familyhealth.data.remote.dto.RegisterRequest
import com.familyhealth.data.repository.UserPreferencesRepository
import com.familyhealth.data.repository.BpRepository
import com.familyhealth.data.repository.GlucoseRepository
import com.familyhealth.data.repository.SubjectRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class OnboardingUiState(
    val displayName: String = "",
    val mode: String = "individual",
    val loading: Boolean = false,
    val error: String? = null,
    val done: Boolean = false,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val api: FamilyHealthApi,
    private val prefs: UserPreferencesRepository,
    private val subjectRepo: SubjectRepository,
    private val bpRepo: BpRepository,
    private val glucoseRepo: GlucoseRepository,
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private val _state = MutableStateFlow(OnboardingUiState())
    val state = _state.asStateFlow()

    fun onNameChange(v: String) = _state.update { it.copy(displayName = v, error = null) }
    fun onModeChange(v: String) = _state.update { it.copy(mode = v) }

    fun submit() {
        val name = _state.value.displayName.trim()
        if (name.isBlank()) {
            _state.update { it.copy(error = "Please enter your name") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            try {
                val user = auth.currentUser ?: error("Not signed in")
                val idToken = user.getIdToken(true).await().token ?: error("No token")
                val householdName = (user.email?.substringBefore("@") ?: name) + "'s Household"

                val response = api.register(
                    RegisterRequest(
                        householdName = householdName,
                        displayName = name,
                        mode = _state.value.mode,
                    )
                )

                if (response.isSuccessful) {
                    val body = response.body()!!
                    prefs.userId = body.userId
                    prefs.householdId = body.householdId
                    prefs.householdType = body.householdType
                    _state.update { it.copy(loading = false, done = true) }
                    viewModelScope.launch {
                        runCatching {
                            subjectRepo.seedFromServer().forEach { subject ->
                                bpRepo.seedFromServer(subject.id)
                                glucoseRepo.seedFromServer(subject.id)
                            }
                        }
                    }
                } else {
                    _state.update { it.copy(loading = false, error = "Registration failed: ${response.code()}") }
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }
}
