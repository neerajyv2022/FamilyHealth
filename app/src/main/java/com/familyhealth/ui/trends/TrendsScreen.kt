package com.familyhealth.ui.trends

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.familyhealth.ui.theme.ClinicalColors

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
                title = { Text("Trends", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(4.dp))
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

            Spacer(Modifier.height(20.dp))

            if (state.loading) {
                Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                return@Scaffold
            }

            state.error?.let { err ->
                Text(err, color = MaterialTheme.colorScheme.error)
                return@Scaffold
            }

            TrendChartCard(
                title = "Blood Pressure",
                icon = Icons.Default.MonitorHeart,
                iconTint = ClinicalColors.BpStage2,
                readingCount = state.bpPoints.sumOf { it.readingCount },
                avgLabel = state.bpPoints.takeIf { it.isNotEmpty() }?.let {
                    val avgSys = it.map { p -> p.avgSystolic }.average().toInt()
                    val avgDia = it.map { p -> p.avgDiastolic }.average().toInt()
                    "Avg $avgSys/$avgDia"
                },
            ) {
                if (state.bpPoints.isEmpty()) {
                    Text(
                        "No BP data for this range",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 32.dp),
                    )
                } else {
                    BpChartComposable(
                        points = state.bpPoints,
                        windowDates = state.windowDates,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            ) {
                listOf(null to "All", "fasting" to "Fasting", "post_meal" to "Post-Meal").forEach { (key, label) ->
                    FilterChip(
                        selected = state.glucoseMealFilter == key,
                        onClick = { vm.setGlucoseMealFilter(key) },
                        label = { Text(label) },
                    )
                }
            }

            TrendChartCard(
                title = "Blood Glucose",
                icon = Icons.Default.WaterDrop,
                iconTint = ClinicalColors.GlucoseHigh,
                readingCount = state.glucosePoints.sumOf { it.readingCount },
                avgLabel = state.glucosePoints.takeIf { it.isNotEmpty() }?.let {
                    val avg = it.map { p -> p.avgValue }.average().toInt()
                    "Avg $avg mg/dL"
                },
            ) {
                if (state.glucosePoints.isEmpty()) {
                    Text(
                        "No glucose data for this range",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 32.dp),
                    )
                } else {
                    GlucoseChartComposable(
                        points = state.glucosePoints,
                        windowDates = state.windowDates,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun TrendChartCard(
    title: String,
    icon: ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    readingCount: Int,
    avgLabel: String?,
    content: @Composable () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.weight(1f))
                if (readingCount > 0) {
                    Text(
                        "$readingCount readings",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (avgLabel != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    avgLabel,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}
