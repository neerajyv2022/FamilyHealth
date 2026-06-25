package com.familyhealth.ui.common

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

private val displayFmt = SimpleDateFormat("MMM d, yyyy  h:mm a", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePicker(
    epochMillis: Long,
    onDateTimeSelected: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val cal = remember(epochMillis) { Calendar.getInstance().also { it.timeInMillis = epochMillis } }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = epochMillis)
    val timePickerState = rememberTimePickerState(
        initialHour = cal.get(Calendar.HOUR_OF_DAY),
        initialMinute = cal.get(Calendar.MINUTE),
        is24Hour = false,
    )

    OutlinedButton(
        onClick = { showDatePicker = true },
        modifier = modifier.fillMaxWidth(),
    ) {
        Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(displayFmt.format(Date(epochMillis)))
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    showTimePicker = true
                }) { Text("Next") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select time") },
            text = {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showTimePicker = false
                    val selectedDay = datePickerState.selectedDateMillis ?: epochMillis
                    val dayCal = Calendar.getInstance().also { it.timeInMillis = selectedDay }
                    dayCal.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                    dayCal.set(Calendar.MINUTE, timePickerState.minute)
                    dayCal.set(Calendar.SECOND, 0)
                    onDateTimeSelected(dayCal.timeInMillis)
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancel") } },
        )
    }
}
