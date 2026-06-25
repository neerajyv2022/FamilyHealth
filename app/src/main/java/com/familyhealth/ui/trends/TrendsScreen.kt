package com.familyhealth.ui.trends

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrendsScreen(
    subjectId: String,
    onBack: () -> Unit,
    vm: TrendsViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()
    val ranges = listOf("week", "month", "quarter", "year")

    LaunchedEffect(subjectId) { vm.load(subjectId, state.range) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trends") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {
            // Range selector
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ranges.forEachIndexed { index, range ->
                    SegmentedButton(
                        selected = state.range == range,
                        onClick = { vm.load(subjectId, range) },
                        shape = SegmentedButtonDefaults.itemShape(index, ranges.size),
                        label = { Text(range.replaceFirstChar { it.uppercase() }) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (state.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Scaffold
            }

            state.error?.let { err ->
                Text(err, color = MaterialTheme.colorScheme.error)
                return@Scaffold
            }

            // BP section
            Text("Blood Pressure", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            if (state.bpPoints.isEmpty()) {
                Text("No BP data for this range", style = MaterialTheme.typography.bodyMedium)
            } else {
                BpChartPlaceholder(state.bpPoints)
            }

            Spacer(Modifier.height(24.dp))

            // Glucose section
            Text("Blood Glucose", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            if (state.glucosePoints.isEmpty()) {
                Text("No glucose data for this range", style = MaterialTheme.typography.bodyMedium)
            } else {
                GlucoseChartPlaceholder(state.glucosePoints)
            }
        }
    }
}

// Placeholder chart composables — replaced with Vico CartesianChartHost in Step 6 implementation
@Composable
private fun BpChartPlaceholder(points: List<BpTrendUiPoint>) {
    Card(modifier = Modifier.fillMaxWidth().height(180.dp)) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${points.size} data points", style = MaterialTheme.typography.bodyMedium)
                points.lastOrNull()?.let {
                    Text(
                        "Latest: ${it.avgSystolic.toInt()}/${it.avgDiastolic.toInt()} mmHg",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun GlucoseChartPlaceholder(points: List<GlucoseTrendUiPoint>) {
    Card(modifier = Modifier.fillMaxWidth().height(180.dp)) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${points.size} data points", style = MaterialTheme.typography.bodyMedium)
                points.groupBy { it.mealContext }.forEach { (ctx, pts) ->
                    Text("$ctx: avg ${pts.last().avgValue.toInt()} mg/dL", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
