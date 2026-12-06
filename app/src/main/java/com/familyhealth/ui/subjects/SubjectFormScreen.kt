package com.familyhealth.ui.subjects

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectFormScreen(
    subjectId: String?,
    onDone: () -> Unit,
    vm: SubjectsViewModel = hiltViewModel(),
) {
    var name by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var sex by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showDobPicker by remember { mutableStateOf(false) }
    val apiDateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") } }
    val displayDateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") } }
    val dobPickerState = rememberDatePickerState(
        initialSelectedDateMillis = dob.takeIf { it.isNotBlank() }?.let {
            runCatching { apiDateFormat.parse(it)?.time }.getOrNull()
        },
    )

    val sexOptions = listOf("M", "F", "Other")
    val relationOptions = listOf("self", "spouse", "child", "parent", "other")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (subjectId == null) "Add Member" else "Edit Member") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (name.isBlank()) { error = "Name is required"; return@TextButton }
                            saving = true
                            vm.save(
                                id = subjectId,
                                name = name,
                                dob = dob.ifBlank { null },
                                sex = sex.ifBlank { null },
                                relation = relation.ifBlank { null },
                                onDone = onDone,
                            )
                        },
                        enabled = !saving,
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
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = { Text("Name *") },
                isError = error != null,
                supportingText = error?.let { { Text(it) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = dob.takeIf { it.isNotBlank() }?.let {
                    runCatching { apiDateFormat.parse(it)?.let(displayDateFormat::format) }.getOrNull()
                }.orEmpty(),
                onValueChange = {},
                readOnly = true,
                label = { Text("Date of Birth") },
                placeholder = { Text("Select date") },
                trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = "Choose date of birth") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().clickable { showDobPicker = true },
            )
            if (showDobPicker) {
                DatePickerDialog(
                    onDismissRequest = { showDobPicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            dobPickerState.selectedDateMillis?.let { dob = apiDateFormat.format(Date(it)) }
                            showDobPicker = false
                        }) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDobPicker = false }) { Text("Cancel") }
                    },
                ) {
                    DatePicker(state = dobPickerState)
                }
            }
            Spacer(Modifier.height(12.dp))

            Text("Sex", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sexOptions.forEach { option ->
                    FilterChip(
                        selected = sex == option,
                        onClick = { sex = if (sex == option) "" else option },
                        label = { Text(option) },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            Text("Relation", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                relationOptions.forEach { option ->
                    FilterChip(
                        selected = relation == option,
                        onClick = { relation = if (relation == option) "" else option },
                        label = { Text(option) },
                    )
                }
            }
        }
    }
}
