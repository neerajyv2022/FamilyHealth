package com.familyhealth.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.FirebaseAuth

private val relTimeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())

private fun mealContextLabel(key: String): String = when (key) {
    "fasting"   -> "Fasting"
    "pre_meal"  -> "Pre-meal"
    "post_meal" -> "Post-meal"
    "random"    -> "Random"
    "bedtime"   -> "Bedtime"
    else        -> key
}

private val avatarColors = listOf(
    Color(0xFF7B61FF),
    Color(0xFFFF6B9D),
    Color(0xFF00BCD4),
    Color(0xFFFFB347),
    Color(0xFF6BCB77),
)

private fun greeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onManageMembers: () -> Unit,
    onAddSubject: () -> Unit,
    onLogBp: (subjectId: String) -> Unit,
    onLogGlucose: (subjectId: String) -> Unit,
    onViewTrends: (subjectId: String) -> Unit,
    onViewHistory: (subjectId: String, subjectName: String) -> Unit,
    onInvite: () -> Unit = {},
    onSignInAgain: () -> Unit = {},
    vm: DashboardViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()
    val user = FirebaseAuth.getInstance().currentUser
    var emailVerified by remember(user?.uid) { mutableStateOf(user?.isEmailVerified ?: true) }
    var bannerDismissed by rememberSaveable(user?.uid) { mutableStateOf(false) }
    var resendMessage by remember { mutableStateOf<String?>(null) }
    var resendLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    fun refreshVerification() {
        scope.launch {
            runCatching {
                user?.reload()?.await()
                user?.isEmailVerified ?: true
            }.onSuccess { emailVerified = it }
        }
    }

    LaunchedEffect(user?.uid) { refreshVerification() }
    DisposableEffect(lifecycleOwner, user?.uid) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshVerification()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        topBar = {
            Column {
              TopAppBar(
                title = {
                    Column {
                        Text(
                            greeting(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(if (state.isIndividual) "My Health" else "Family Health", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    if (!state.isIndividual) {
                        IconButton(onClick = onInvite) {
                            Icon(Icons.Default.PersonAdd, contentDescription = "Invite family member")
                        }
                        IconButton(onClick = onManageMembers) {
                            Icon(Icons.Default.Group, contentDescription = "Manage members")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
              )
              if (!emailVerified && !bannerDismissed) {
                  EmailVerificationBanner(
                      resendLoading = resendLoading,
                      resendMessage = resendMessage,
                      onDismiss = { bannerDismissed = true },
                      onResend = {
                          scope.launch {
                              val currentUser = FirebaseAuth.getInstance().currentUser
                              if (currentUser == null) return@launch
                              resendLoading = true
                              resendMessage = null
                              runCatching { currentUser.sendEmailVerification().await() }
                                  .onSuccess { resendMessage = "Verification email sent." }
                                  .onFailure { resendMessage = "Could not send email. Try again." }
                              resendLoading = false
                          }
                      },
                  )
              }
              SeedRestoreBanner(
                  seedState = state.seedState,
                  onRetry = vm::retrySeed,
                  onSignInAgain = onSignInAgain,
              )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddSubject,
                containerColor = MaterialTheme.colorScheme.primary,
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add family member", tint = Color.White)
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = vm::refresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            when {
                state.loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                state.summaries.isEmpty() && state.seedState == com.familyhealth.data.repository.SeedState.Running -> {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text("Restoring your data…")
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
                            icon = if (state.isIndividual) Icons.Default.Person else Icons.Default.GroupAdd,
                            message = if (state.isIndividual)
                                "No profile yet.\nTap + to set up your health profile."
                            else
                                "No family members yet.\nTap + to add the first profile.",
                            ctaLabel = if (state.isIndividual) "Set Up Profile" else "Add Member",
                            onCta = onAddSubject,
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = padding,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    ) {
                        item { Spacer(Modifier.height(4.dp)) }
                        itemsIndexed(state.summaries, key = { _, s -> s.subject.id }) { index, summary ->
                            SubjectSummaryCard(
                                summary = summary,
                                avatarColor = avatarColors[index % avatarColors.size],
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
}

@Composable
private fun SeedRestoreBanner(
    seedState: com.familyhealth.data.repository.SeedState,
    onRetry: () -> Unit,
    onSignInAgain: () -> Unit,
) {
    val message = when (seedState) {
        com.familyhealth.data.repository.SeedState.Idle,
        com.familyhealth.data.repository.SeedState.Done -> null
        com.familyhealth.data.repository.SeedState.Running -> "Restoring your data…"
        is com.familyhealth.data.repository.SeedState.Failed -> when (seedState.reason) {
            com.familyhealth.data.repository.SeedFailure.Offline -> "You're offline. Saved readings will appear when you reconnect."
            com.familyhealth.data.repository.SeedFailure.Server -> "Couldn't restore your data. Please retry."
            com.familyhealth.data.repository.SeedFailure.Auth -> "Your session expired. Sign in again to restore your data."
        }
    } ?: return

    Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (seedState == com.familyhealth.data.repository.SeedState.Running) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(12.dp))
            }
            Text(message, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            when (seedState) {
                is com.familyhealth.data.repository.SeedState.Failed -> when (seedState.reason) {
                    com.familyhealth.data.repository.SeedFailure.Auth -> TextButton(onClick = onSignInAgain) {
                        Text("Sign in again")
                    }
                    else -> TextButton(onClick = onRetry) { Text("Retry") }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun EmailVerificationBanner(
    resendLoading: Boolean,
    resendMessage: String?,
    onDismiss: () -> Unit,
    onResend: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Please verify your email", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                resendMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
            TextButton(onClick = onResend, enabled = !resendLoading) {
                if (resendLoading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                else Text("Resend")
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Dismiss email verification message")
            }
        }
    }
}

@Composable
private fun SubjectSummaryCard(
    summary: SubjectSummary,
    avatarColor: Color,
    onLogBp: () -> Unit,
    onLogGlucose: () -> Unit,
    onViewTrends: () -> Unit,
    onTapCard: () -> Unit,
) {
    val subject = summary.subject
    Card(
        onClick = onTapCard,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SubjectAvatar(name = subject.name, color = avatarColor)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        subject.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    subject.relation?.let {
                        Text(
                            it.replaceFirstChar { c -> c.uppercase() },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                val hasAnyReading = summary.latestBp != null || summary.latestGlucose != null
                if (!hasAnyReading) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = avatarColor.copy(alpha = 0.1f),
                    ) {
                        Text(
                            "New",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = avatarColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Reading tiles
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ReadingTile(
                    label = "Blood Pressure",
                    value = summary.latestBp?.let { "${it.systolic}/${it.diastolic}" } ?: "—",
                    unit = if (summary.latestBp != null) "mmHg" else null,
                    badge = summary.latestBp?.let { bpLabel(it.systolic, it.diastolic) },
                    badgeColor = summary.latestBp?.let { bpColor(it.systolic, it.diastolic) },
                    time = summary.latestBp?.ts,
                    noteSnippet = summary.latestBp?.note?.takeIf { it.isNotBlank() }?.take(40),
                    tintColor = avatarColor,
                    modifier = Modifier.weight(1f),
                )
                ReadingTile(
                    label = "Glucose",
                    value = summary.latestGlucose?.let { "${it.valueMgdl.toInt()}" } ?: "—",
                    unit = if (summary.latestGlucose != null) "mg/dL" else null,
                    badge = summary.latestGlucose?.let { glucoseLabel(it.valueMgdl, it.mealContext) },
                    badgeColor = summary.latestGlucose?.let { glucoseColor(it.valueMgdl, it.mealContext) },
                    time = summary.latestGlucose?.ts,
                    subtitle = summary.latestGlucose?.let { mealContextLabel(it.mealContext) },
                    noteSnippet = summary.latestGlucose?.note?.takeIf { it.isNotBlank() }?.take(40),
                    tintColor = avatarColor,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(14.dp))

            // Action buttons — tinted with the member's avatar color
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Log BP" to onLogBp, "Glucose" to onLogGlucose, "Trends" to onViewTrends).forEach { (label, action) ->
                    FilledTonalButton(
                        onClick = action,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = avatarColor.copy(alpha = 0.12f),
                            contentColor = avatarColor,
                        ),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectAvatar(name: String, color: Color) {
    val initials = name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
    Box(
        modifier = Modifier
            .size(52.dp)
            .background(color, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            initials,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ReadingTile(
    label: String,
    value: String,
    unit: String?,
    badge: String?,
    badgeColor: Color?,
    time: Long?,
    tintColor: Color,
    subtitle: String? = null,
    noteSnippet: String? = null,
    modifier: Modifier = Modifier,
) {
    val a11yDesc = buildString {
        append(label)
        if (value != "—") {
            append(": $value")
            if (unit != null) append(" $unit")
            if (badge != null) append(", $badge")
        } else {
            append(": no reading")
        }
    }
    Surface(
        modifier = modifier.semantics { contentDescription = a11yDesc },
        shape = RoundedCornerShape(14.dp),
        color = tintColor.copy(alpha = 0.07f),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    value,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                if (unit != null) {
                    Spacer(Modifier.width(4.dp))
                    Text(
                        unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (badge != null && badgeColor != null) {
                Spacer(Modifier.height(4.dp))
                ClinicalBadge(label = badge, color = badgeColor)
            }
            subtitle?.let {
                Spacer(Modifier.height(2.dp))
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            noteSnippet?.let {
                Spacer(Modifier.height(2.dp))
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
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
}
