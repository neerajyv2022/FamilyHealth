package com.familyhealth.ui.entry.glucose

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.repository.GlucoseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GlucoseEntryState(
    val value: String = "",
    val mealContext: String? = null,
    val note: String = "",
    val ts: Long = System.currentTimeMillis(),
    val valueError: String? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class GlucoseEntryViewModel @Inject constructor(
    private val repo: GlucoseRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(GlucoseEntryState())
    val state = _state.asStateFlow()

    fun onValueChange(v: String) {
        val err = v.toFloatOrNull()?.let { if (it < 10f || it > 600f) "10–600 mg/dL" else null }
        _state.update { it.copy(value = v, valueError = err) }
    }

    fun onMealContextChange(v: String?) = _state.update { it.copy(mealContext = v) }
    fun onNoteChange(v: String) = _state.update { it.copy(note = v) }
    fun onTsChange(ts: Long) = _state.update { it.copy(ts = ts) }

    fun save(subjectId: String) {
        val s = _state.value
        val floatVal = s.value.toFloatOrNull()

        if (floatVal == null || floatVal < 10f || floatVal > 600f) {
            _state.update { it.copy(valueError = "Enter a valid glucose value (10–600 mg/dL)") }
            return
        }
        if (s.mealContext == null) {
            _state.update { it.copy(error = "Meal context is required") }
            return
        }

        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            try {
                repo.add(
                    subjectId = subjectId,
                    ts = s.ts,
                    valueMgdl = floatVal,
                    mealContext = s.mealContext,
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
