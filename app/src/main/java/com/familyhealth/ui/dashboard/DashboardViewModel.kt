package com.familyhealth.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.local.dao.BpReadingDao
import com.familyhealth.data.local.dao.GlucoseReadingDao
import com.familyhealth.data.local.entity.BpReadingEntity
import com.familyhealth.data.local.entity.GlucoseReadingEntity
import com.familyhealth.data.repository.SubjectRepository
import com.familyhealth.domain.model.Subject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SubjectSummary(
    val subject: Subject,
    val latestBp: BpReadingEntity?,
    val latestGlucose: GlucoseReadingEntity?,
)

data class DashboardUiState(
    val summaries: List<SubjectSummary> = emptyList(),
    val loading: Boolean = true,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val subjectRepo: SubjectRepository,
    private val bpDao: BpReadingDao,
    private val glucoseDao: GlucoseReadingDao,
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            subjectRepo.observeAll().collect { subjects ->
                val summaries = subjects.map { subject ->
                    SubjectSummary(
                        subject = subject,
                        latestBp = bpDao.getLatestForSubject(subject.id),
                        latestGlucose = glucoseDao.getLatestForSubject(subject.id),
                    )
                }
                _state.update { it.copy(summaries = summaries, loading = false) }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val subjects = subjectRepo.observeAll().first()
            val summaries = subjects.map { subject ->
                SubjectSummary(
                    subject = subject,
                    latestBp = bpDao.getLatestForSubject(subject.id),
                    latestGlucose = glucoseDao.getLatestForSubject(subject.id),
                )
            }
            _state.update { it.copy(summaries = summaries, loading = false) }
        }
    }
}
