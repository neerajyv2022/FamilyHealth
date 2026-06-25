package com.familyhealth.ui.entry.glucose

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
import com.familyhealth.domain.model.MealContext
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
        topBar = {
            TopAppBar(
                title = { Text("Log Blood Glucose") },
                navigationIcon = {
                    IconButton(onClick = onSaved) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { vm.save(subjectId) },
                        enabled = !state.loading && state.valueError == null && state.mealContext != null,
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
            OutlinedTextField(
                value = state.value,
                onValueChange = vm::onValueChange,
                label = { Text("Glucose *") },
                suffix = { Text("mg/dL") },
                isError = state.valueError != null,
                supportingText = state.valueError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Text("Meal Context *", style = MaterialTheme.typography.labelMedium)
            if (state.mealContext == null) {
                Text("Required — select one", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            // Two rows to fit all 5 options on narrow screens
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MealContext.entries.take(3).forEach { mc ->
                    FilterChip(
                        selected = state.mealContext == mc.key,
                        onClick = { vm.onMealContextChange(mc.key) },
                        label = { Text(mc.label) },
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MealContext.entries.drop(3).forEach { mc ->
                    FilterChip(
                        selected = state.mealContext == mc.key,
                        onClick = { vm.onMealContextChange(mc.key) },
                        label = { Text(mc.label) },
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
        }
    }
}
