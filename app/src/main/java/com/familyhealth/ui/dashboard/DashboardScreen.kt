package com.familyhealth.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.familyhealth.data.local.entity.BpReadingEntity
import com.familyhealth.data.local.entity.GlucoseReadingEntity
import com.familyhealth.domain.model.Subject
import com.familyhealth.ui.common.ClinicalBadge
import com.familyhealth.ui.common.EmptyState
import com.familyhealth.ui.theme.bpColor
import com.familyhealth.ui.theme.bpLabel
import com.familyhealth.ui.theme.glucoseColor
import com.familyhealth.ui.theme.glucoseLabel
import java.text.SimpleDateFormat
import java.util.*

private val relTimeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onManageMembers: () -> Unit,
    onAddSubject: () -> Unit,
    onLogBp: (subjectId: String) -> Unit,
    onLogGlucose: (subjectId: String) -> Unit,
    onViewTrends: (subjectId: String) -> Unit,
    onViewHistory: (subjectId: String, subjectName: String) -> Unit,
    vm: DashboardViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Family Health", fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = onManageMembers) {
                        Icon(Icons.Default.Group, contentDescription = "Manage members")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddSubject) {
                Icon(Icons.Default.Add, contentDescription = "Add family member")
            }
        },
    ) { padding ->
        when {
            state.loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.summaries.isEmpty() -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        message = "No family members yet.\nTap + to add the first profile.",
                        ctaLabel = "Add Member",
                        onCta = onAddSubject,
                    )
                }
            }
            else -> {
                LazyColumn(
                    contentPadding = padding,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    item { Spacer(Modifier.height(4.dp)) }
                    items(state.summaries, key = { it.subject.id }) { summary ->
                        SubjectSummaryCard(
                            summary = summary,
                            onLogBp = { onLogBp(summary.subject.id) },
                            onLogGlucose = { onLogGlucose(summary.subject.id) },
                            onViewTrends = { onViewTrends(summary.subject.id) },
                            onTapCard = { onViewHistory(summary.subject.id, summary.subject.name) },
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
private fun SubjectSummaryCard(
    summary: SubjectSummary,
    onLogBp: () -> Unit,
    onLogGlucose: () -> Unit,
    onViewTrends: () -> Unit,
    onTapCard: () -> Unit,
) {
    val subject = summary.subject
    Card(
        onClick = onTapCard,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            // Header row: avatar + name
            Row(verticalAlignment = Alignment.CenterVertically) {
                SubjectAvatar(name = subject.name)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(subject.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    subject.relation?.let {
                        Text(
                            it.replaceFirstChar { c -> c.uppercase() },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(10.dp))

            // Latest readings row
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LatestReadingChip(
                    label = "BP",
                    value = summary.latestBp?.let { "${it.systolic}/${it.diastolic}" } ?: "—",
                    badge = summary.latestBp?.let { bpLabel(it.systolic) },
                    badgeColor = summary.latestBp?.let { bpColor(it.systolic) },
                    time = summary.latestBp?.ts,
                    modifier = Modifier.weight(1f),
                )
                LatestReadingChip(
                    label = "Glucose",
                    value = summary.latestGlucose?.let { "${it.valueMgdl.toInt()} mg/dL" } ?: "—",
                    badge = summary.latestGlucose?.let { glucoseLabel(it.valueMgdl) },
                    badgeColor = summary.latestGlucose?.let { glucoseColor(it.valueMgdl) },
                    time = summary.latestGlucose?.ts,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(12.dp))

            // Action buttons
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onLogBp, modifier = Modifier.weight(1f)) {
                    Text("Log BP", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(onClick = onLogGlucose, modifier = Modifier.weight(1f)) {
                    Text("Glucose", style = MaterialTheme.typography.labelSmall)
                }
                OutlinedButton(onClick = onViewTrends, modifier = Modifier.weight(1f)) {
                    Text("Trends", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun SubjectAvatar(name: String) {
    val initials = name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
    Box(
        modifier = Modifier
            .size(44.dp)
            .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            initials,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun LatestReadingChip(
    label: String,
    value: String,
    badge: String?,
    badgeColor: Color?,
    time: Long?,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        if (badge != null && badgeColor != null) {
            Spacer(Modifier.height(4.dp))
            ClinicalBadge(label = badge, color = badgeColor)
        }
        time?.let {
            Spacer(Modifier.height(2.dp))
            Text(
                relTimeFmt.format(Date(it)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
