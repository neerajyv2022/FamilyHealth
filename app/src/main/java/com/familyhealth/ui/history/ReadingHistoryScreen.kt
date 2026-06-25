package com.familyhealth.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
    vm: ReadingHistoryViewModel = hiltViewModel(),
) {
    LaunchedEffect(subjectId) { vm.init(subjectId) }

    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(subjectName) },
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
                .padding(padding),
        ) {
            TabRow(selectedTabIndex = state.selectedTab) {
                Tab(
                    selected = state.selectedTab == 0,
                    onClick = { vm.selectTab(0) },
                    text = { Text("Blood Pressure") },
                )
                Tab(
                    selected = state.selectedTab == 1,
                    onClick = { vm.selectTab(1) },
                    text = { Text("Glucose") },
                )
            }

            when (state.selectedTab) {
                0 -> {
                    if (state.bpReadings.isEmpty()) {
                        EmptyState(message = "No blood pressure readings yet.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(16.dp),
                        ) {
                            items(state.bpReadings, key = { it.id }) { reading ->
                                BpReadingCard(reading = reading)
                            }
                        }
                    }
                }
                1 -> {
                    if (state.glucoseReadings.isEmpty()) {
                        EmptyState(message = "No glucose readings yet.")
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(16.dp),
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
