package com.familyhealth.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.local.dao.BpReadingDao
import com.familyhealth.data.local.dao.GlucoseReadingDao
import com.familyhealth.data.local.entity.BpReadingEntity
import com.familyhealth.data.local.entity.GlucoseReadingEntity
import com.familyhealth.data.repository.SubjectRepository
import com.familyhealth.data.repository.SeedState
import com.familyhealth.data.repository.SessionRepository
import com.familyhealth.data.repository.UserPreferencesRepository
import com.familyhealth.domain.model.Subject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withTimeoutOrNull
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
    val isIndividual: Boolean = false,
    val isRefreshing: Boolean = false,
    val seedState: SeedState = SeedState.Idle,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val subjectRepo: SubjectRepository,
    private val bpDao: BpReadingDao,
    private val glucoseDao: GlucoseReadingDao,
    private val prefs: UserPreferencesRepository,
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val isIndividual: Boolean = prefs.isIndividual

    private val _state = MutableStateFlow(DashboardUiState(isIndividual = isIndividual))
    val state = _state.asStateFlow()

    init {
        observeSummaries()
        sessionRepository.seedState
            .onEach { seedState -> _state.update { it.copy(seedState = seedState) } }
            .launchIn(viewModelScope)
    }

    fun retrySeed() = sessionRepository.retrySeed()

    fun refresh() {
        if (_state.value.isRefreshing) return
        viewModelScope.launch {
            _state.update { it.copy(isRefreshing = true) }
            try {
                sessionRepository.retrySeed()
                withTimeoutOrNull(60_000) {
                    sessionRepository.seedState.first {
                        it == SeedState.Running || it is SeedState.Failed
                    }
                    sessionRepository.seedState.first { it != SeedState.Running }
                }
            } finally {
                _state.update { it.copy(isRefreshing = false) }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeSummaries() {
        subjectRepo.observeAll()
            .flatMapLatest { subjects ->
                if (subjects.isEmpty()) {
                    flowOf(DashboardUiState(summaries = emptyList(), loading = false, isIndividual = isIndividual))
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
                        DashboardUiState(summaries = array.toList(), loading = false, isIndividual = isIndividual)
                    }
                }
            }
            .onEach { summaryState ->
                _state.update {
                    it.copy(
                        summaries = summaryState.summaries,
                        loading = summaryState.loading,
                        isIndividual = summaryState.isIndividual,
                    )
                }
            }
            .launchIn(viewModelScope)
    }
}
