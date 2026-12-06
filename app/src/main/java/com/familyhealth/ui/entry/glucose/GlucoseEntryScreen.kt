package com.familyhealth.ui.entry.glucose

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
fun GlucoseEntryScreen(
    subjectId: String,
    onSaved: () -> Unit,
    vm: GlucoseEntryViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()

    LaunchedEffect(state.saved) { if (state.saved) onSaved() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Log Blood Glucose", fontWeight = FontWeight.SemiBold) },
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

            // Reading card
            FormSection(title = "Reading") {
                OutlinedTextField(
                    value = state.value,
                    onValueChange = vm::onValueChange,
                    label = { Text("Glucose") },
                    suffix = { Text("mg/dL") },
                    isError = state.valueError != null,
                    supportingText = state.valueError?.let { { Text(it) } },
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Meal context card
            FormSection(title = "Meal Context") {
                if (state.mealContext == null) {
                    Text(
                        "Required — select one",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                // Primary toggle: Fasting | Post-Meal (the two ADA reference contexts)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    listOf("fasting" to "Fasting", "post_meal" to "Post-Meal").forEachIndexed { index, (key, label) ->
                        SegmentedButton(
                            selected = state.mealContext == key,
                            onClick = { vm.onMealContextChange(key) },
                            shape = SegmentedButtonDefaults.itemShape(index, 2),
                            label = { Text(label) },
                        )
                    }
                }
                // Secondary chips: other contexts
                Text(
                    "Other",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("pre_meal" to "Pre-Meal", "random" to "Random", "bedtime" to "Bedtime").forEach { (key, label) ->
                        FilterChip(
                            selected = state.mealContext == key,
                            onClick = { vm.onMealContextChange(if (state.mealContext == key) null else key) },
                            label = { Text(label) },
                        )
                    }
                }
            }

            // When card
            FormSection(title = "When") {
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
                enabled = !state.loading && state.valueError == null && state.mealContext != null,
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
