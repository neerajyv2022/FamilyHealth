package com.familyhealth.ui.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.repository.SubjectRepository
import com.familyhealth.domain.model.Subject
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubjectsViewModel @Inject constructor(
    private val repo: SubjectRepository,
) : ViewModel() {

    val subjects = repo.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun save(
        id: String?,
        name: String,
        dob: String?,
        sex: String?,
        relation: String?,
        onDone: () -> Unit,
    ) {
        val householdId = "" // TODO: retrieve from stored preferences after auth registration
        viewModelScope.launch {
            if (id == null) {
                repo.add(name, dob, sex, relation, null, householdId)
            } else {
                val current = subjects.value.firstOrNull { it.id == id } ?: return@launch
                repo.update(
                    current.copy(name = name, dob = dob, sex = sex, relation = relation)
                )
            }
            onDone()
        }
    }

    fun archive(id: String) {
        viewModelScope.launch { repo.archive(id) }
    }
}
