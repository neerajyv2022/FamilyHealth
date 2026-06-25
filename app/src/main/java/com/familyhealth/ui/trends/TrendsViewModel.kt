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
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class TrendsViewModel @Inject constructor(
    private val bpDao: BpReadingDao,
    private val glucoseDao: GlucoseReadingDao,
) : ViewModel() {

    private val _state = MutableStateFlow(TrendsUiState())
    val state = _state.asStateFlow()

    private val dayFmt = SimpleDateFormat("MMM d", Locale.getDefault())

    fun load(subjectId: String, range: String) {
        _state.update { it.copy(loading = true, error = null, range = range) }
        viewModelScope.launch {
            try {
                val cutoff = cutoffMillis(range)

                val bpPoints = bpDao.observeForSubject(subjectId).first()
                    .filter { it.ts >= cutoff }
                    .groupBy { dayFmt.format(Date(it.ts)) }
                    .entries
                    .sortedBy { it.key }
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
                    .groupBy { dayFmt.format(Date(it.ts)) to it.mealContext }
                    .entries
                    .sortedBy { it.key.first }
                    .map { (key, readings) ->
                        GlucoseTrendUiPoint(
                            bucket = key.first,
                            mealContext = key.second,
                            avgValue = readings.map { it.valueMgdl.toDouble() }.average(),
                            readingCount = readings.size,
                        )
                    }

                _state.update {
                    it.copy(loading = false, bpPoints = bpPoints, glucosePoints = glucosePoints)
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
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
