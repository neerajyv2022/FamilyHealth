package com.familyhealth.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.familyhealth.ui.common.BpReadingCard
import com.familyhealth.ui.common.EmptyState
import com.familyhealth.ui.common.GlucoseReadingCard
import com.familyhealth.ui.theme.ClinicalColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingHistoryScreen(
    subjectId: String,
    subjectName: String,
    onBack: () -> Unit,
    onLogBp: () -> Unit,
    onLogGlucose: () -> Unit,
    vm: ReadingHistoryViewModel = hiltViewModel(),
) {
    LaunchedEffect(subjectId) { vm.init(subjectId) }

    val state by vm.state.collectAsState()
    var showReferences by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(subjectName, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showReferences = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Clinical references")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = if (state.selectedTab == 0) onLogBp else onLogGlucose,
                icon = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.White) },
                text = {
                    Text(
                        if (state.selectedTab == 0) "Add BP" else "Add Glucose",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                containerColor = MaterialTheme.colorScheme.primary,
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            TabRow(
                selectedTabIndex = state.selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary,
            ) {
                Tab(
                    selected = state.selectedTab == 0,
                    onClick = { vm.selectTab(0) },
                    text = {
                        Text(
                            "Blood Pressure",
                            fontWeight = if (state.selectedTab == 0) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                )
                Tab(
                    selected = state.selectedTab == 1,
                    onClick = { vm.selectTab(1) },
                    text = {
                        Text(
                            "Glucose",
                            fontWeight = if (state.selectedTab == 1) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                )
            }

            when (state.selectedTab) {
                0 -> {
                    if (state.bpReadings.isEmpty()) {
                        EmptyState(
                            message = "No blood pressure readings yet.\nTap + Add BP to log one.",
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                        ) {
                            items(state.bpReadings, key = { it.id }) { reading ->
                                BpReadingCard(reading = reading)
                            }
                        }
                    }
                }
                1 -> {
                    if (state.glucoseReadings.isEmpty()) {
                        EmptyState(
                            message = "No glucose readings yet.\nTap + Add Glucose to log one.",
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                        ) {
                            items(state.glucoseReadings, key = { it.id }) { reading ->
                                GlucoseReadingCard(reading = reading)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReferences) {
        ModalBottomSheet(onDismissRequest = { showReferences = false }) {
            ClinicalReferencesSheet()
        }
    }
}

@Composable
private fun ClinicalReferencesSheet() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Clinical References", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

        // Blood Pressure
        Text(
            "Blood Pressure — ACC/AHA 2017",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        listOf(
            Triple(ClinicalColors.BpNormal,   "Normal",   "< 120 mmHg  AND  < 80 mmHg"),
            Triple(ClinicalColors.BpElevated,  "Elevated", "120–129  AND  < 80"),
            Triple(ClinicalColors.BpStage1,    "Stage 1",  "130–139  OR  80–89"),
            Triple(ClinicalColors.BpStage2,    "Stage 2",  "≥ 140  OR  ≥ 90"),
            Triple(ClinicalColors.BpCrisis,    "Crisis",   "> 180  OR  > 120"),
        ).forEach { (color, label, range) ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier.padding(top = 3.dp).size(10.dp),
                    shape = MaterialTheme.shapes.small,
                    color = color,
                    content = {},
                )
                Column {
                    Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(range, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text(
            "Classified on the worse of systolic or diastolic.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
        )

        HorizontalDivider()

        // Glucose
        Text(
            "Blood Glucose — ADA Standards of Medical Care 2024",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        listOf(
            Triple(ClinicalColors.GlucoseLow,      "Low",      "< 70 mg/dL"),
            Triple(ClinicalColors.GlucoseNormal,   "Normal",   "70–99 mg/dL"),
            Triple(ClinicalColors.GlucoseElevated, "Elevated", "100–125 mg/dL"),
            Triple(ClinicalColors.GlucoseHigh,     "High",     "≥ 126 mg/dL"),
        ).forEach { (color, label, range) ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    modifier = Modifier.padding(top = 3.dp).size(10.dp),
                    shape = MaterialTheme.shapes.small,
                    color = color,
                    content = {},
                )
                Column {
                    Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text(range, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Text(
            "Fasting reference ranges.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
        )

        HorizontalDivider()

        Text(
            "These ranges help identify readings that may warrant clinical attention. They are not a diagnosis.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
