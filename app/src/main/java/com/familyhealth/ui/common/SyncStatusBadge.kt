package com.familyhealth.ui.common

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.familyhealth.data.local.entity.SyncStatus
import com.familyhealth.ui.theme.ClinicalColors

@Composable
fun SyncStatusBadge(syncStatus: SyncStatus, modifier: Modifier = Modifier) {
    when (syncStatus) {
        SyncStatus.SYNCED -> {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Synced",
                tint = ClinicalColors.BpNormal.copy(alpha = 0.7f),
                modifier = modifier.size(16.dp),
            )
        }
        SyncStatus.PENDING -> {
            Row(
                modifier = modifier
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, ClinicalColors.InfoBlue, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.CloudUpload,
                    contentDescription = null,
                    tint = ClinicalColors.InfoBlue,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = "Syncing…",
                    color = ClinicalColors.InfoBlue,
                    fontSize = 11.sp,
                )
            }
        }
        SyncStatus.FAILED -> {
            Row(
                modifier = modifier
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(12.dp),
                )
                Text(
                    text = "Sync failed",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 11.sp,
                )
            }
        }
    }
}
