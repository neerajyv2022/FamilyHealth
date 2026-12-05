package com.familyhealth.ui.common

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familyhealth.data.local.entity.SyncStatus

@Composable
fun SyncStatusBadge(syncStatus: SyncStatus, modifier: Modifier = Modifier) {
    val (label, color) = when (syncStatus) {
        SyncStatus.PENDING -> return  // transient; show nothing until we know it failed
        SyncStatus.SYNCED  -> return
        SyncStatus.FAILED  -> "Sync failed" to MaterialTheme.colorScheme.error
    }
    Text(
        text = label,
        color = color,
        fontSize = 11.sp,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, color, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}
