package com.familyhealth.ui.trends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.familyhealth.data.remote.api.FamilyHealthApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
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
    val range: String = "month",
    val bpPoints: List<BpTrendUiPoint> = emptyList(),
    val glucosePoints: List<GlucoseTrendUiPoint> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class TrendsViewModel @Inject constructor(
    private val api: FamilyHealthApi,
) : ViewModel() {

    private val _state = MutableStateFlow(TrendsUiState())
    val state = _state.asStateFlow()

    fun load(subjectId: String, range: String) {
        _state.update { it.copy(loading = true, error = null, range = range) }
        viewModelScope.launch {
            try {
                val bpRes = api.getBpTrend(subjectId, range)
                val glucoseRes = api.getGlucoseTrend(subjectId, range)

                val bpPoints = if (bpRes.isSuccessful) {
                    bpRes.body()?.map { row ->
                        BpTrendUiPoint(
                            bucket = row["bucket"] as? String ?: "",
                            avgSystolic = (row["avgSystolic"] as? Number)?.toDouble() ?: 0.0,
                            avgDiastolic = (row["avgDiastolic"] as? Number)?.toDouble() ?: 0.0,
                            avgPulse = (row["avgPulse"] as? Number)?.toDouble(),
                            readingCount = (row["readingCount"] as? Number)?.toInt() ?: 0,
                        )
                    } ?: emptyList()
                } else emptyList()

                val glucosePoints = if (glucoseRes.isSuccessful) {
                    glucoseRes.body()?.map { row ->
                        GlucoseTrendUiPoint(
                            bucket = row["bucket"] as? String ?: "",
                            mealContext = row["mealContext"] as? String ?: "",
                            avgValue = (row["avgValue"] as? Number)?.toDouble() ?: 0.0,
                            readingCount = (row["readingCount"] as? Number)?.toInt() ?: 0,
                        )
                    } ?: emptyList()
                } else emptyList()

                _state.update {
                    it.copy(loading = false, bpPoints = bpPoints, glucosePoints = glucosePoints)
                }
            } catch (e: Exception) {
                _state.update { it.copy(loading = false, error = e.message) }
            }
        }
    }
}
