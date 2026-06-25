package com.familyhealth.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.local.dao.BpReadingDao
import com.familyhealth.data.local.dao.GlucoseReadingDao
import com.familyhealth.data.local.entity.BpReadingEntity
import com.familyhealth.data.local.entity.GlucoseReadingEntity
import com.familyhealth.data.repository.SubjectRepository
import com.familyhealth.data.repository.UserPreferencesRepository
import com.familyhealth.domain.model.Subject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class SubjectSummary(
    val subject: Subject,
    val latestBp: BpReadingEntity?,
    val latestGlucose: GlucoseReadingEntity?,
)

data class DashboardUiState(
    val summaries: List<SubjectSummary> = emptyList(),
    val loading: Boolean = true,
    val isIndividual: Boolean = false,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val subjectRepo: SubjectRepository,
    private val bpDao: BpReadingDao,
    private val glucoseDao: GlucoseReadingDao,
    private val prefs: UserPreferencesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState(isIndividual = prefs.isIndividual))
    val state = _state.asStateFlow()

    init {
        observeSummaries()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeSummaries() {
        subjectRepo.observeAll()
            .flatMapLatest { subjects ->
                if (subjects.isEmpty()) {
                    flowOf(DashboardUiState(summaries = emptyList(), loading = false))
                } else {
                    val summaryFlows = subjects.map { subject ->
                        combine(
                            bpDao.observeForSubject(subject.id).map { it.firstOrNull() },
                            glucoseDao.observeForSubject(subject.id).map { it.firstOrNull() },
                        ) { latestBp, latestGlucose ->
                            SubjectSummary(subject, latestBp, latestGlucose)
                        }
                    }
                    combine(*summaryFlows.toTypedArray()) { array ->
                        DashboardUiState(summaries = array.toList(), loading = false)
                    }
                }
            }
            .onEach { _state.value = it }
            .launchIn(viewModelScope)
    }
}
