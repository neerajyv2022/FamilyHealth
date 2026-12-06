package com.familyhealth.ui.trends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.local.dao.BpReadingDao
import com.familyhealth.data.local.dao.GlucoseReadingDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class BpTrendUiPoint(
    val bucket: String,
    val avgSystolic: Double,
    val avgDiastolic: Double,
    val avgPulse: Double?,
    val readingCount: Int,
)

data class GlucoseTrendUiPoint(
    val bucket: String,
    val mealContext: String,
    val avgValue: Double,
    val readingCount: Int,
)

data class TrendsUiState(
    val range: String = "week",
    val bpPoints: List<BpTrendUiPoint> = emptyList(),
    val glucosePoints: List<GlucoseTrendUiPoint> = emptyList(),
    val windowDates: List<String> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val glucoseMealFilter: String? = null,
)

@HiltViewModel
class TrendsViewModel @Inject constructor(
    private val bpDao: BpReadingDao,
    private val glucoseDao: GlucoseReadingDao,
) : ViewModel() {

    private val _state = MutableStateFlow(TrendsUiState())
    val state = _state.asStateFlow()

    private val dayFmt = SimpleDateFormat("MMM d", Locale.getDefault())
    private var currentSubjectId: String = ""

    fun load(subjectId: String, range: String) {
        currentSubjectId = subjectId
        _state.update { it.copy(loading = true, error = null, range = range) }
        viewModelScope.launch {
            try {
                val cutoff = cutoffMillis(range)
                val windowDates = generateWindowDates(range)
                val mealFilter = _state.value.glucoseMealFilter

                val bpPoints = bpDao.observeForSubject(subjectId).first()
                    .filter { it.ts >= cutoff }
                    .groupBy { dayFmt.format(Date(it.ts)) }
                    .entries
                    .sortedBy { windowDates.indexOf(it.key) }
                    .map { (day, readings) ->
                        BpTrendUiPoint(
                            bucket = day,
                            avgSystolic = readings.map { it.systolic.toDouble() }.average(),
                            avgDiastolic = readings.map { it.diastolic.toDouble() }.average(),
                            avgPulse = readings.mapNotNull { it.pulse?.toDouble() }
                                .takeIf { it.isNotEmpty() }?.average(),
                            readingCount = readings.size,
                        )
                    }

                val glucosePoints = glucoseDao.observeForSubject(subjectId).first()
                    .filter { it.ts >= cutoff }
                    .let { readings -> if (mealFilter != null) readings.filter { it.mealContext == mealFilter } else readings }
                    .groupBy { dayFmt.format(Date(it.ts)) to it.mealContext }
                    .entries
                    .sortedBy { windowDates.indexOf(it.key.first) }
                    .map { (key, readings) ->
                        GlucoseTrendUiPoint(
                            bucket = key.first,
                            mealContext = key.second,
                            avgValue = readings.map { it.valueMgdl.toDouble() }.average(),
                            readingCount = readings.size,
                        )
                    }

                _state.update {
                    it.copy(
                        loading = false,
                        bpPoints = bpPoints,
                        glucosePoints = glucosePoints,
                        windowDates = windowDates,
                    )
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }

    fun setGlucoseMealFilter(filter: String?) {
        _state.update { it.copy(glucoseMealFilter = filter) }
        if (currentSubjectId.isNotEmpty()) load(currentSubjectId, _state.value.range)
    }

    private fun rangeDays(range: String) = when (range) {
        "week" -> 7; "month" -> 30; "quarter" -> 90; "year" -> 365; else -> 7
    }

    private fun generateWindowDates(range: String): List<String> {
        val days = rangeDays(range)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -(days - 1))
        }
        return (0 until days).map {
            val label = dayFmt.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            label
        }
    }

    private fun cutoffMillis(range: String): Long {
        val now = System.currentTimeMillis()
        return when (range) {
            "week"    -> now - 7L  * 24 * 60 * 60 * 1000
            "month"   -> now - 30L * 24 * 60 * 60 * 1000
            "quarter" -> now - 90L * 24 * 60 * 60 * 1000
            "year"    -> now - 365L * 24 * 60 * 60 * 1000
            else      -> now - 7L  * 24 * 60 * 60 * 1000
        }
    }
}
