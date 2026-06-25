package com.familyhealth.ui.entry.bp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.repository.BpRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BpEntryState(
    val systolic: String = "",
    val diastolic: String = "",
    val pulse: String = "",
    val arm: String? = null,
    val position: String? = null,
    val note: String = "",
    val ts: Long = System.currentTimeMillis(),
    val systolicError: String? = null,
    val diastolicError: String? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class BpEntryViewModel @Inject constructor(
    private val repo: BpRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(BpEntryState())
    val state = _state.asStateFlow()

    fun onSystolicChange(v: String) {
        val err = v.toIntOrNull()?.let { if (it < 60 || it > 250) "60–250 mmHg" else null }
        _state.update { it.copy(systolic = v, systolicError = err) }
    }

    fun onDiastolicChange(v: String) {
        val err = v.toIntOrNull()?.let { if (it < 40 || it > 150) "40–150 mmHg" else null }
        _state.update { it.copy(diastolic = v, diastolicError = err) }
    }

    fun onPulseChange(v: String) = _state.update { it.copy(pulse = v) }
    fun onArmChange(v: String?) = _state.update { it.copy(arm = v) }
    fun onPositionChange(v: String?) = _state.update { it.copy(position = v) }
    fun onNoteChange(v: String) = _state.update { it.copy(note = v) }
    fun onTsChange(ts: Long) = _state.update { it.copy(ts = ts) }

    fun save(subjectId: String) {
        val s = _state.value
        val systolicVal = s.systolic.toIntOrNull()
        val diastolicVal = s.diastolic.toIntOrNull()

        if (systolicVal == null || systolicVal < 60 || systolicVal > 250) {
            _state.update { it.copy(systolicError = "Enter a valid systolic (60–250)") }
            return
        }
        if (diastolicVal == null || diastolicVal < 40 || diastolicVal > 150) {
            _state.update { it.copy(diastolicError = "Enter a valid diastolic (40–150)") }
            return
        }

        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                repo.add(
                    subjectId = subjectId,
                    ts = s.ts,
                    systolic = systolicVal,
                    diastolic = diastolicVal,
                    pulse = s.pulse.toIntOrNull(),
                    arm = s.arm,
                    position = s.position,
                    photoUrl = null,
                    note = s.note.ifBlank { null },
                )
                _state.update { it.copy(loading = false, saved = true) }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }
}
