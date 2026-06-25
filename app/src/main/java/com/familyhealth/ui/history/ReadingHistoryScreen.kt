package com.familyhealth.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.familyhealth.ui.common.BpReadingCard
import com.familyhealth.ui.common.EmptyState
import com.familyhealth.ui.common.GlucoseReadingCard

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
}
