package com.familyhealth.ui.subjects

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.familyhealth.data.local.entity.SyncStatus
import com.familyhealth.domain.model.Subject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectListScreen(
    onAddSubject: () -> Unit,
    onEditSubject: (String) -> Unit,
    onSelectSubject: (String) -> Unit,
    onViewTrends: (String) -> Unit,
    vm: SubjectsViewModel = hiltViewModel(),
) {
    val subjects by vm.subjects.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Family Members") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddSubject) {
                Icon(Icons.Default.Add, contentDescription = "Add member")
            }
        },
    ) { padding ->
        if (subjects.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No family members yet.\nTap + to add one.", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding)) {
                items(subjects, key = { it.id }) { subject ->
                    SubjectCard(
                        subject = subject,
                        onSelect = { onSelectSubject(subject.id) },
                        onEdit = { onEditSubject(subject.id) },
                        onTrends = { onViewTrends(subject.id) },
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: Subject,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onTrends: () -> Unit,
) {
    ListItem(
        headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(subject.name)
                if (subject.syncStatus == SyncStatus.PENDING) {
                    Spacer(Modifier.width(6.dp))
                    Badge { Text("sync") }
                }
            }
        },
        supportingContent = {
            Text(listOfNotNull(subject.relation, subject.dob).joinToString(" · "))
        },
        trailingContent = {
            Row {
                IconButton(onClick = onTrends) {
                    Icon(Icons.Default.ShowChart, contentDescription = "Trends")
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
            }
        },
        modifier = Modifier.clickable { onSelect() },
    )
}
