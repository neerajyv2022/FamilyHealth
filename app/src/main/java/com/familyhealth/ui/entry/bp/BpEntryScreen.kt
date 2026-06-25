package com.familyhealth.ui.entry.bp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Log Blood Pressure", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onSaved) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(4.dp))

            // Readings card
            FormSection(title = "Readings") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = state.systolic,
                        onValueChange = vm::onSystolicChange,
                        label = { Text("Systolic") },
                        suffix = { Text("mmHg") },
                        isError = state.systolicError != null,
                        supportingText = state.systolicError?.let { { Text(it) } },
                        shape = RoundedCornerShape(12.dp),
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
                        shape = RoundedCornerShape(12.dp),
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
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Context card
            FormSection(title = "Context") {
                SectionLabel("Arm")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("left" to "Left", "right" to "Right").forEach { (key, label) ->
                        FilterChip(
                            selected = state.arm == key,
                            onClick = { vm.onArmChange(if (state.arm == key) null else key) },
                            label = { Text(label) },
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                SectionLabel("Position")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("sitting" to "Sitting", "standing" to "Standing", "lying" to "Lying").forEach { (key, label) ->
                        FilterChip(
                            selected = state.position == key,
                            onClick = { vm.onPositionChange(if (state.position == key) null else key) },
                            label = { Text(label) },
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                SectionLabel("When")
                DateTimePicker(
                    epochMillis = state.ts,
                    onDateTimeSelected = vm::onTsChange,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Note card
            FormSection(title = "Note") {
                OutlinedTextField(
                    value = state.note,
                    onValueChange = vm::onNoteChange,
                    label = { Text("Optional note") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                )
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(8.dp))

            // Primary save action
            Button(
                onClick = { vm.save(subjectId) },
                enabled = !state.loading && state.systolicError == null && state.diastolicError == null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                if (state.loading) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text("Save Reading", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            TextButton(
                onClick = { onGlucose(subjectId) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Log Glucose Instead", color = MaterialTheme.colorScheme.primary)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            content()
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
