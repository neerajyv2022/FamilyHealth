package com.familyhealth.ui.entry.bp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.familyhealth.ui.common.DateTimePicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BpEntryScreen(
    subjectId: String,
    onSaved: () -> Unit,
    onGlucose: (String) -> Unit,
    vm: BpEntryViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(state.saved) { if (state.saved) onSaved() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log Blood Pressure") },
                navigationIcon = {
                    IconButton(onClick = onSaved) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { vm.save(subjectId) },
                        enabled = !state.loading && state.systolicError == null && state.diastolicError == null,
                    ) { Text("Save") }
                },
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = state.systolic,
                    onValueChange = vm::onSystolicChange,
                    label = { Text("Systolic") },
                    suffix = { Text("mmHg") },
                    isError = state.systolicError != null,
                    supportingText = state.systolicError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = state.diastolic,
                    onValueChange = vm::onDiastolicChange,
                    label = { Text("Diastolic") },
                    suffix = { Text("mmHg") },
                    isError = state.diastolicError != null,
                    supportingText = state.diastolicError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = state.pulse,
                onValueChange = vm::onPulseChange,
                label = { Text("Pulse (optional)") },
                suffix = { Text("bpm") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Arm", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("left" to "Left", "right" to "Right").forEach { (key, label) ->
                    FilterChip(
                        selected = state.arm == key,
                        onClick = { vm.onArmChange(if (state.arm == key) null else key) },
                        label = { Text(label) },
                    )
                }
            }

            Text("Position", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("sitting" to "Sitting", "standing" to "Standing", "lying" to "Lying").forEach { (key, label) ->
                    FilterChip(
                        selected = state.position == key,
                        onClick = { vm.onPositionChange(if (state.position == key) null else key) },
                        label = { Text(label) },
                    )
                }
            }

            Text("When", style = MaterialTheme.typography.labelMedium)
            DateTimePicker(
                epochMillis = state.ts,
                onDateTimeSelected = vm::onTsChange,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = state.note,
                onValueChange = vm::onNoteChange,
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
            )

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { onGlucose(subjectId) },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Log Glucose Instead") }
        }
    }
}
