package com.familyhealth.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.local.dao.BpReadingDao
import com.familyhealth.data.local.dao.GlucoseReadingDao
import com.familyhealth.data.local.entity.BpReadingEntity
import com.familyhealth.data.local.entity.GlucoseReadingEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class ReadingHistoryUiState(
    val bpReadings: List<BpReadingEntity> = emptyList(),
    val glucoseReadings: List<GlucoseReadingEntity> = emptyList(),
    val selectedTab: Int = 0,
)

@HiltViewModel
class ReadingHistoryViewModel @Inject constructor(
    private val bpDao: BpReadingDao,
    private val glucoseDao: GlucoseReadingDao,
) : ViewModel() {

    private val _subjectId = MutableStateFlow<String?>(null)
    private val _selectedTab = MutableStateFlow(0)

    val state: StateFlow<ReadingHistoryUiState> = combine(
        _subjectId.filterNotNull().flatMapLatest { id -> bpDao.observeForSubject(id) },
        _subjectId.filterNotNull().flatMapLatest { id -> glucoseDao.observeForSubject(id) },
        _selectedTab,
    ) { bpList, glucoseList, tab ->
        ReadingHistoryUiState(
            bpReadings = bpList,
            glucoseReadings = glucoseList,
            selectedTab = tab,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReadingHistoryUiState())

    fun init(subjectId: String) {
        _subjectId.value = subjectId
    }

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }
}
