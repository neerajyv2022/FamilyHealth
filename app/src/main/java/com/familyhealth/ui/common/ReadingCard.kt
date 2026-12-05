package com.familyhealth.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.familyhealth.data.local.entity.BpReadingEntity
import com.familyhealth.data.local.entity.GlucoseReadingEntity
import com.familyhealth.ui.theme.bpColor
import com.familyhealth.ui.theme.bpLabel
import com.familyhealth.ui.theme.glucoseColor
import com.familyhealth.ui.theme.glucoseLabel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val timeFmt = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

@Composable
fun BpReadingCard(reading: BpReadingEntity, modifier: Modifier = Modifier) {
    val bandColor = bpColor(reading.systolic, reading.diastolic)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(bandColor)
            )
            Column(
                Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "${reading.systolic} / ${reading.diastolic}",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    ClinicalBadge(
                        label = bpLabel(reading.systolic, reading.diastolic),
                        color = bandColor,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    reading.pulse?.let {
                        Text("$it bpm", style = MaterialTheme.typography.bodySmall)
                    }
                    reading.arm?.let {
                        Text(it.replaceFirstChar { c -> c.uppercase() }, style = MaterialTheme.typography.bodySmall)
                    }
                    reading.position?.let {
                        Text(it.replaceFirstChar { c -> c.uppercase() }, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        timeFmt.format(Date(reading.ts)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SyncStatusBadge(reading.syncStatus)
                }
                reading.note?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun GlucoseReadingCard(reading: GlucoseReadingEntity, modifier: Modifier = Modifier) {
    val bandColor = glucoseColor(reading.valueMgdl)
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
                Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(bandColor)
            )
            Column(
                Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "${reading.valueMgdl.toInt()} mg/dL",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    ClinicalBadge(
                        label = glucoseLabel(reading.valueMgdl),
                        color = bandColor,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    mealContextLabel(reading.mealContext),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        timeFmt.format(Date(reading.ts)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SyncStatusBadge(reading.syncStatus)
                }
                reading.note?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private fun mealContextLabel(key: String): String = when (key) {
    "fasting"   -> "Fasting"
    "pre_meal"  -> "Pre-meal"
    "post_meal" -> "Post-meal"
    "random"    -> "Random"
    "bedtime"   -> "Bedtime"
    else        -> key
}
