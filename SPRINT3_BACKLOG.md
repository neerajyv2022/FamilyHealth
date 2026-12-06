# FamilyHealth — Sprint 3 Backlog (Revision 2)

**Author:** Architect  
**Date:** 2026-12-06 (Revision 2 — Owner correction applied)  
**Sprint goal:** Journey 1 complete end-to-end — a user can log readings offline, sync them to backend, see them on a correct individual-first dashboard, and restore them on a fresh install. Notes, meal context, and clinical labels are accurate throughout.  
**Deadline:** 2026-12-13 (7 days)  
**Design principle:** individual-first; family is an add-on; TimescaleDB (free, deliberate, migrations work — not to be replaced).

---

## Owner Correction Applied

**S3-01 and S3-02 are DROPPED.**

TimescaleDB is a deliberate design choice. It is free (self-hosted), and migrations 004 and 005 — which create the hypertables and continuous aggregates for bp_readings and glucose_readings — have already been confirmed to work. The TrendsService month/quarter/year queries against `bp_daily` and `glucose_daily` continuous aggregates are correct and needed; rewriting them for plain Postgres was premature. These two tickets are removed from the backlog entirely.

This unblocks the Trends screen for all time ranges (week/month/quarter/year) without any backend changes.

---

## Journey 1 Scope

> Manual Health Logging → Offline-first entry (BP + Glucose, with note + meal context) → SyncWorker uploads to backend → Individual dashboard shows latest readings with correct clinical labels → Reading History shows full list → Trends screen shows charts filterable by meal context → Restore on reinstall.

---

## Gap Analysis

### A. Android — Manual Logging

| Item | File(s) | Status |
|------|---------|--------|
| BpEntryScreen + ViewModel | `ui/entry/bp/BpEntryScreen.kt`, `BpEntryViewModel.kt` | EXISTS — form complete, validates ranges, offline save, enqueues sync |
| GlucoseEntryScreen + ViewModel | `ui/entry/glucose/GlucoseEntryScreen.kt`, `GlucoseEntryViewModel.kt` | EXISTS — 5-chip meal context, clinical ranges, note field |
| Notes field — BP | `BpEntryScreen.kt:132`, `BpEntryViewModel.kt:19,49,78` | EXISTS — `note` in state, passed to `repo.add()`, stored in Room, synced via SyncWorker |
| Notes field — Glucose | `GlucoseEntryScreen.kt:121`, `GlucoseEntryViewModel.kt:16,38,63` | EXISTS — same path end-to-end |
| Meal context — UI | `GlucoseEntryScreen.kt:76–109` | EXISTS but **NEEDS UX WORK** — 5 filter chips in 2 rows; Fasting and Post-Meal should be a prominent primary toggle; Pre-Meal/Random/Bedtime secondary |
| BpReadingEntity, GlucoseReadingEntity | `data/local/entity/` | EXISTS — syncStatus, syncId, all clinical fields including note |
| Edit/delete a reading | (none) | **MISSING** — no UPDATE/DELETE in DAOs or ViewModels; not blocking MVP |

---

### B. Android — Family/Individual Dashboard

| Item | File(s) | Status |
|------|---------|--------|
| DashboardScreen | `ui/dashboard/DashboardScreen.kt` | EXISTS — subject cards, reading tiles, action buttons |
| DashboardViewModel | `ui/dashboard/DashboardViewModel.kt` | EXISTS — `isIndividual` from `UserPreferencesRepository`, combines Room flows |
| `isIndividual` state | `DashboardViewModel.kt:37` | EXISTS — `prefs.isIndividual` read on init |
| Dashboard title | `DashboardScreen.kt:79` | **NEEDS CHANGE** — hardcodes `"Family Health"` for all users; individual users should see `"My Health"` |
| Dashboard header actions | `DashboardScreen.kt:83–89` | **NEEDS CHANGE** — Invite + Manage Members buttons shown for individual users who have no family |
| Pull-to-refresh | — | **MISSING** — no way to refresh from server; stale on second device; DashboardViewModel has no `refresh()` |
| Server→device restore on login | — | **MISSING** — fresh install shows empty; addressed by S3-03 (seed on login) |
| Glucose meal context in tile | `DashboardScreen.kt:216–225` | **MISSING** — `ReadingTile` for glucose shows value + clinical badge but not meal context; "Normal 120 mg/dL" is ambiguous without knowing if it's fasting or post-meal |
| Note indicator on tile | `DashboardScreen.kt:206–226` | **MISSING** — `ReadingTile` has no note slot; notes are stored and shown in ReadingCard but invisible on the dashboard |
| Individual mode empty state copy | `DashboardScreen.kt:111–125` | **NEEDS CHANGE** — hardcoded "No family members yet" wrong for individual users (S3-05) |

---

### C. Android — Sync

| Item | File(s) | Status |
|------|---------|--------|
| SyncWorker | `data/sync/SyncWorker.kt` | EXISTS — uploads PENDING subjects→bp→glucose in FK order; passes note, mealContext; 409 = success |
| One-time sync on write | `BpRepository.kt:50` | EXISTS — enqueues REPLACE policy on each `add()` |
| Periodic sync for PENDING records | — | **MISSING** — PENDING records stuck with no retry until next write (S3-04) |
| WORK_NAME policy inconsistency | `BpRepository.kt:50` vs `SubjectRepository.kt:68` | **NEEDS CHANGE** — BpRepository uses REPLACE, SubjectRepository uses KEEP; can cancel in-flight sync (S3-04) |
| Downstream sync (server → Room) | — | **MISSING** — no GET path in repositories; FamilyHealthApi has no GET subjects/bp/glucose Retrofit calls (S3-03) |

---

### D. Backend — Logging Endpoints

| Item | File(s) | Status |
|------|---------|--------|
| POST /bp, POST /glucose, POST /subjects | backend controllers + services | EXISTS |
| GET /bp/:subjectId, GET /glucose/:subjectId, GET /subjects | backend controllers | EXISTS — returns last 50 |
| GET endpoints in Android Retrofit interface | `data/remote/api/FamilyHealthApi.kt` | **MISSING** — only POST endpoints; GET calls absent (S3-03) |

---

### E. Backend — Trends (TimescaleDB stays — all ranges work)

| Item | File(s) | Status |
|------|---------|--------|
| GET /trends/bp/:subjectId?range=week | `trends/trends.service.ts:64–85` | EXISTS — raw query on bp_readings |
| GET /trends/glucose/:subjectId?range=week | `trends/trends.service.ts:146–163` | EXISTS — raw query on glucose_readings |
| GET /trends/bp?range=month/quarter/year | `trends/trends.service.ts:98–136` | EXISTS — queries bp_daily continuous aggregate; works correctly with TimescaleDB |
| GET /trends/glucose?range=month/quarter/year | `trends/trends.service.ts:174–207` | EXISTS — queries glucose_daily continuous aggregate; works with TimescaleDB |
| Meal context filter on glucose trends | `trends/trends.controller.ts`, `trends/trends.service.ts` | **MISSING** — no `?mealContext=` parameter; glucose trends mix fasting + post-meal + random readings into one average, which is clinically misleading |

---

### F. Backend — Database Migrations (TimescaleDB stays)

| Item | File(s) | Status |
|------|---------|--------|
| bp_readings hypertable | `migrations/004-create-bp-readings.ts` | EXISTS — creates hypertable, bp_daily cagg, compression policy; works with TimescaleDB |
| glucose_readings hypertable | `migrations/005-create-glucose-readings.ts` | EXISTS — same pattern; works with TimescaleDB |
| docker-compose images | `backend/docker-compose.yml:3` | EXISTS — `timescale/timescaledb:latest-pg15`; correct; keep as-is |

---

### G. Android — Clinical Accuracy (Glucose Classification)

| Item | File(s) | Status |
|------|---------|--------|
| `glucoseColor(valueMgdl)` | `ui/theme/ClinicalColors.kt:56–61` | **CLINICALLY WRONG** — applies fasting reference ranges to ALL readings regardless of meal context. A post-meal glucose of 115 mg/dL shows as "Elevated" when ADA says < 140 mg/dL at 2h post-meal is normal. |
| `glucoseLabel(valueMgdl)` | `ui/theme/ClinicalColors.kt:63–68` | **CLINICALLY WRONG** — same issue; misleads users taking post-meal readings |
| ADA post-meal thresholds | — | **MISSING** — fasting: Normal < 100; post-meal 2h: Normal < 140; both Low < 70 |
| Call sites | `ReadingCard.kt:127–128`, `DashboardScreen.kt:219–220` | **NEED UPDATE** — must pass mealContext so correct thresholds are applied |

---

### H. Android — Trends UX (Glucose Meal Context Filter)

| Item | File(s) | Status |
|------|---------|--------|
| TrendsScreen time range selector | `ui/trends/TrendsScreen.kt:57–66` | EXISTS — SegmentedButton row: Week/Month/Quarter/Year |
| TrendsScreen BP chart | `ui/trends/TrendsScreen.kt:82–107`, `BpChartComposable.kt` | EXISTS — works for all ranges |
| TrendsScreen glucose chart | `ui/trends/TrendsScreen.kt:111–135`, `GlucoseChartComposable.kt` | EXISTS — works for all ranges but mixes all meal contexts in one average |
| Glucose meal context filter chip | — | **MISSING** — no way to view fasting-only or post-meal-only glucose trends; averaging all contexts gives a clinically meaningless line |
| Backend filter support | `trends/trends.service.ts` | **MISSING** — `getGlucoseTrend()` has no `mealContext` parameter |

---

## Sprint 3 Tickets

> Format matches DELIVERY_PHASES.md. All new tickets are DISCOVERY status until Owner approves.

| ID | Title | Priority | Agent | Validator | Status | Rationale |
|----|-------|----------|-------|-----------|--------|-----------|
| S3-03 | Add GET endpoints to FamilyHealthApi + downstream seed on login | HIGH | Android Developer | Architect | backlog | No server→device restore; reinstall loses all data; GET endpoints exist on backend but absent from Retrofit interface |
| S3-04 | Add periodic WorkManager sync + fix WORK_NAME policy inconsistency | HIGH | Android Developer | Architect | backlog | PENDING records stuck with no retry; BpRepository (REPLACE) vs SubjectRepository (KEEP) can cancel in-flight sync |
| S3-05 | Individual mode empty state copy in DashboardScreen | LOW | UI/UX Engineer | Architect | backlog | Hardcoded "No family members yet" wrong for individual-mode users |
| S3-06 | Family dashboard individual-first screen pass | HIGH | UI/UX Engineer | Architect | backlog | Title "Family Health" shows for all; invite/manage buttons show for individual users; no pull-to-refresh |
| S3-07 | Backend: add meal-context filter to GET /trends/glucose | MEDIUM | Backend Engineer | Architect | backlog | Glucose trends mix fasting + post-meal; clinically meaningless without filtering; needs optional `?mealContext=` param |
| S3-08 | Android: glucose meal-context filter chip in TrendsScreen | MEDIUM | UI/UX Engineer | Architect | backlog | Depends on S3-07; adds All/Fasting/Post-Meal filter to glucose chart so users can see meaningful trend lines |
| S3-09 | Fasting/Post-Meal primary toggle in GlucoseEntryScreen | MEDIUM | UI/UX Engineer | Architect | backlog | 5-chip 2-row layout is clunky; Fasting and Post-Meal are the two ADA-reference contexts and should be a prominent toggle |
| S3-10 | Reading type labels: glucose context in dashboard tile + meal-aware clinical classification | HIGH | UI/UX Engineer | Architect | backlog | Dashboard tile shows "Normal 120 mg/dL" for glucose without meal context, which is clinically ambiguous; glucoseColor/glucoseLabel apply fasting thresholds to all readings — a correctness bug |

---

## Ticket Detail

### S3-03 — Add GET endpoints to FamilyHealthApi + downstream seed on login

**Files to change:**
- `app/src/main/java/com/familyhealth/data/remote/api/FamilyHealthApi.kt`
- `app/src/main/java/com/familyhealth/data/remote/dto/ReadingDtos.kt` (add response DTOs)
- `app/src/main/java/com/familyhealth/data/repository/SubjectRepository.kt`
- `app/src/main/java/com/familyhealth/data/repository/BpRepository.kt`
- `app/src/main/java/com/familyhealth/data/repository/GlucoseRepository.kt`
- `app/src/main/java/com/familyhealth/ui/auth/LoginViewModel.kt` or `OnboardingViewModel.kt`

**What to do:**

`FamilyHealthApi.kt` — add three GET calls:
```kotlin
@GET("subjects")
suspend fun getSubjects(): Response<List<SubjectResponse>>

@GET("bp/{subjectId}")
suspend fun getBpReadings(
    @Path("subjectId") subjectId: String,
    @Query("limit") limit: Int = 200,
): Response<List<BpReadingResponse>>

@GET("glucose/{subjectId}")
suspend fun getGlucoseReadings(
    @Path("subjectId") subjectId: String,
    @Query("limit") limit: Int = 200,
): Response<List<GlucoseReadingResponse>>
```

`ReadingDtos.kt` — add `SubjectResponse`, `BpReadingResponse`, `GlucoseReadingResponse` data classes matching backend JSON (use `@SerializedName` for snake_case fields; include `note` and `mealContext` fields).

`SubjectRepository.kt` — add `suspend fun seedFromServer()`: call `getSubjects()`, for each subject upsert into local Room with `syncStatus = SYNCED` (use `OnConflictStrategy.IGNORE` so local PENDING records are not overwritten).

`BpRepository.kt` — add `suspend fun seedFromServer(subjectId: String)`: call `getBpReadings(subjectId)`, upsert into Room with `syncStatus = SYNCED`.

`GlucoseRepository.kt` — same for glucose.

`LoginViewModel.kt` / `OnboardingViewModel.kt` — after successful login (existing user) or register, call `subjectRepo.seedFromServer()` and for each returned subject call `bpRepo.seedFromServer(subjectId)` and `glucoseRepo.seedFromServer(subjectId)`. Run as background coroutine — do not block UI transition to Dashboard.

**Acceptance:** Uninstall → reinstall → login → Dashboard shows previously logged readings within a few seconds.

---

### S3-04 — Add periodic WorkManager sync + fix WORK_NAME policy inconsistency

**Files to change:**
- `app/src/main/java/com/familyhealth/data/sync/SyncWorker.kt`
- `app/src/main/java/com/familyhealth/data/repository/BpRepository.kt`
- `app/src/main/java/com/familyhealth/data/repository/SubjectRepository.kt`
- `app/src/main/java/com/familyhealth/data/repository/GlucoseRepository.kt`
- `app/src/main/java/com/familyhealth/FamilyHealthApp.kt`

**What to do:**

`SyncWorker.kt` — add a second companion function:
```kotlin
fun buildPeriodicRequest(): PeriodicWorkRequest =
    PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
        .setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        )
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
        .build()
```

Add `const val PERIODIC_WORK_NAME = "SyncWorkerPeriodic"` to companion.

`FamilyHealthApp.kt` — in `onCreate()`, after Hilt init:
```kotlin
WorkManager.getInstance(this).enqueueUniquePeriodicWork(
    SyncWorker.PERIODIC_WORK_NAME,
    ExistingPeriodicWorkPolicy.KEEP,
    SyncWorker.buildPeriodicRequest(),
)
```

Policy inconsistency fix:
- `BpRepository.kt:50`: change `ExistingWorkPolicy.REPLACE` → `ExistingWorkPolicy.KEEP` so an in-progress sync is not cancelled when a second reading is saved quickly.
- Also update `GlucoseRepository.kt` if it has the same REPLACE policy (verify before changing).

**Acceptance:** Force-stop app, add a BP reading in airplane mode, restore network; reading syncs within 15 minutes without opening the app.

---

### S3-05 — Individual mode empty state copy in DashboardScreen

**Files to change:**
- `app/src/main/java/com/familyhealth/ui/dashboard/DashboardScreen.kt`

**What to do:**

Lines 118–124 in `DashboardScreen.kt`, inside `state.summaries.isEmpty()` branch:

```kotlin
EmptyState(
    icon = if (state.isIndividual) Icons.Default.Person else Icons.Default.GroupAdd,
    message = if (state.isIndividual)
        "No profile yet.\nTap + to set up your health profile."
    else
        "No family members yet.\nTap + to add the first profile.",
    ctaLabel = if (state.isIndividual) "Set Up Profile" else "Add Member",
    onCta = onAddSubject,
)
```

**Acceptance:** New individual-mode user sees "No profile yet" rather than "No family members yet".

---

### S3-06 — Family dashboard individual-first screen pass

**Files to change:**
- `app/src/main/java/com/familyhealth/ui/dashboard/DashboardScreen.kt`
- `app/src/main/java/com/familyhealth/ui/dashboard/DashboardViewModel.kt`

**What to do:**

**DashboardViewModel.kt** — add refresh support:

1. Add `isRefreshing: Boolean = false` to `DashboardUiState`.
2. Add a `refresh()` function:
   ```kotlin
   fun refresh() {
       _state.update { it.copy(isRefreshing = true) }
       viewModelScope.launch {
           try {
               subjectRepo.seedFromServer()
               state.value.summaries.forEach { summary ->
                   bpRepo.seedFromServer(summary.subject.id)
                   glucoseRepo.seedFromServer(summary.subject.id)
               }
           } catch (_: Exception) {}
           _state.update { it.copy(isRefreshing = false) }
       }
   }
   ```
   Inject `BpRepository` and `GlucoseRepository` into the ViewModel. Depends on S3-03 for `seedFromServer()` methods.

**DashboardScreen.kt** — three changes:

1. **Title adaptation** (line 79):
   ```kotlin
   Text(if (state.isIndividual) "My Health" else "Family Health", fontWeight = FontWeight.Bold)
   ```

2. **Hide invite + manage-members for individual mode** (lines 83–89):
   ```kotlin
   if (!state.isIndividual) {
       IconButton(onClick = onInvite) {
           Icon(Icons.Default.PersonAdd, contentDescription = "Invite family member")
       }
       IconButton(onClick = onManageMembers) {
           Icon(Icons.Default.Group, contentDescription = "Manage members")
       }
   }
   ```

3. **Pull-to-refresh** — wrap the content `when` block with `PullToRefreshBox`:
   ```kotlin
   PullToRefreshBox(
       isRefreshing = state.isRefreshing,
       onRefresh = vm::refresh,
   ) {
       // existing when { loading / empty / list } block
   }
   ```
   Import: `androidx.compose.material3.pulltorefresh.PullToRefreshBox` (available in Compose BOM 2024.10.01+).

**Acceptance:**
- Individual user sees "My Health" title and no invite/manage buttons.
- Family user sees "Family Health" title with invite + manage buttons.
- Swipe down triggers refresh and shows indicator while `isRefreshing` is true.
- Note: refresh calls `seedFromServer()` which requires S3-03 to be merged first.

---

### S3-07 — Backend: add meal-context filter to GET /trends/glucose

**Files to change:**
- `backend/src/trends/trends.controller.ts`
- `backend/src/trends/trends.service.ts`

**What to do:**

`trends.controller.ts` — add optional query param to `getGlucoseTrend()`:
```typescript
@Get('glucose/:subjectId')
@UseGuards(FirebaseAuthGuard)
getGlucoseTrend(
  @Param('subjectId') subjectId: string,
  @Query('range') range: string,
  @Query('mealContext') mealContext?: string,
  @CurrentUser() user: User,
) {
  return this.trendsService.getGlucoseTrend(user.householdId, subjectId, range, mealContext);
}
```

`trends.service.ts` — update `getGlucoseTrend()` signature and add filter:

```typescript
async getGlucoseTrend(
  householdId: string,
  subjectId: string,
  range: string,
  mealContext?: string,
): Promise<...> {
```

For the week branch (lines 146–163), add an optional WHERE clause. The parameterized query should become:
```sql
AND g.subject_id = $1
AND g.ts >= NOW() - $2::interval
```
If `mealContext` is provided, append `AND g.meal_context = $3` and add `mealContext` to the params array. Use the existing whitelist pattern for safety (validate against known keys: fasting, pre_meal, post_meal, random, bedtime — reject silently if unknown by returning empty).

Apply the same pattern to the month/quarter/year branch.

**Acceptance:** `GET /trends/glucose/:id?range=week&mealContext=fasting` returns only fasting readings. `GET /trends/glucose/:id?range=week` (no filter) returns all readings as before.

---

### S3-08 — Android: glucose meal-context filter chip in TrendsScreen

**Depends on:** S3-07 (backend must accept `?mealContext=` before this ships)

**Files to change:**
- `app/src/main/java/com/familyhealth/ui/trends/TrendsScreen.kt`
- `app/src/main/java/com/familyhealth/ui/trends/TrendsViewModel.kt`
- `app/src/main/java/com/familyhealth/data/remote/api/FamilyHealthApi.kt`

**What to do:**

`FamilyHealthApi.kt` — add optional `mealContext` param to the glucose trends call:
```kotlin
@GET("trends/glucose/{subjectId}")
suspend fun getTrendGlucose(
    @Path("subjectId") subjectId: String,
    @Query("range") range: String,
    @Query("mealContext") mealContext: String? = null,
): Response<TrendGlucoseResponse>
```

`TrendsViewModel.kt` — add filter to state:
```kotlin
data class TrendsUiState(
    // existing fields...
    val glucoseMealFilter: String? = null,  // null = All
)
```
Add `fun setGlucoseMealFilter(filter: String?)` that updates state and calls `loadGlucose()` with the new filter. `loadGlucose()` passes `mealContext = state.glucoseMealFilter` to the API call.

`TrendsScreen.kt` — add filter chips above the GlucoseChartCard (after `Spacer(Modifier.height(16.dp))` following the BP card):
```kotlin
Row(
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
) {
    listOf(null to "All", "fasting" to "Fasting", "post_meal" to "Post-Meal").forEach { (key, label) ->
        FilterChip(
            selected = state.glucoseMealFilter == key,
            onClick = { vm.setGlucoseMealFilter(key) },
            label = { Text(label) },
        )
    }
}
```
Place this row immediately before the `TrendChartCard` for Blood Glucose.

**Acceptance:** Selecting "Fasting" in TrendsScreen shows only fasting glucose readings in the chart. "All" restores combined view. BP chart is unaffected.

---

### S3-09 — Fasting/Post-Meal primary toggle in GlucoseEntryScreen

**Files to change:**
- `app/src/main/java/com/familyhealth/ui/entry/glucose/GlucoseEntryScreen.kt`

**What to do:**

Replace the entire `FormSection("Meal Context")` body (lines 76–109) with a two-tier layout:

```kotlin
FormSection(title = "Meal Context") {
    if (state.mealContext == null) {
        Text(
            "Required — select one",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
    // Primary toggle: Fasting | Post-Meal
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
```

No ViewModel or DB changes needed — `mealContext` values remain unchanged.

**Acceptance:** GlucoseEntryScreen shows Fasting and Post-Meal as a prominent segmented toggle. Pre-Meal, Random, and Bedtime appear below as secondary chips. Selecting any option sets `mealContext` correctly. Selecting an already-selected secondary chip deselects it.

---

### S3-10 — Reading type labels: glucose context in dashboard tile + meal-aware clinical classification

**Files to change:**
- `app/src/main/java/com/familyhealth/ui/theme/ClinicalColors.kt`
- `app/src/main/java/com/familyhealth/ui/dashboard/DashboardScreen.kt`
- `app/src/main/java/com/familyhealth/ui/common/ReadingCard.kt`

**What to do:**

#### Part 1: Meal-context-aware clinical classification

`ClinicalColors.kt` — update `glucoseColor` and `glucoseLabel` to accept meal context:

```kotlin
fun glucoseColor(valueMgdl: Float, mealContext: String = "fasting"): Color {
    val low = valueMgdl < 70f
    val isPostMeal = mealContext == "post_meal"
    return when {
        low           -> ClinicalColors.GlucoseLow
        isPostMeal    -> when {
            valueMgdl < 140f -> ClinicalColors.GlucoseNormal
            valueMgdl < 200f -> ClinicalColors.GlucoseElevated
            else             -> ClinicalColors.GlucoseHigh
        }
        else          -> when {   // fasting / pre_meal / random / bedtime — use fasting thresholds
            valueMgdl < 100f -> ClinicalColors.GlucoseNormal
            valueMgdl < 126f -> ClinicalColors.GlucoseElevated
            else             -> ClinicalColors.GlucoseHigh
        }
    }
}

fun glucoseLabel(valueMgdl: Float, mealContext: String = "fasting"): String {
    val isPostMeal = mealContext == "post_meal"
    return when {
        valueMgdl < 70f  -> "Low"
        isPostMeal       -> if (valueMgdl < 140f) "Normal" else if (valueMgdl < 200f) "Elevated" else "High"
        else             -> if (valueMgdl < 100f) "Normal" else if (valueMgdl < 126f) "Elevated" else "High"
    }
}
```

**Update all call sites** to pass `mealContext`:
- `ReadingCard.kt:127–128`: `glucoseColor(reading.valueMgdl, reading.mealContext)` and `glucoseLabel(reading.valueMgdl, reading.mealContext)`
- `DashboardScreen.kt:219–220`: `glucoseLabel(it.valueMgdl, it.mealContext)` and `glucoseColor(it.valueMgdl, it.mealContext)`

#### Part 2: Meal context subtitle on dashboard glucose tile

`DashboardScreen.kt` — add `subtitle: String?` parameter to `ReadingTile`:

```kotlin
@Composable
private fun ReadingTile(
    label: String,
    value: String,
    unit: String?,
    badge: String?,
    badgeColor: Color?,
    time: Long?,
    tintColor: Color,
    subtitle: String? = null,          // ← new
    noteSnippet: String? = null,       // ← new
    modifier: Modifier = Modifier,
)
```

Inside `ReadingTile`, add after the badge row:
```kotlin
subtitle?.let {
    Text(
        it,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
    )
}
noteSnippet?.let {
    Text(
        it,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
    )
}
```

Pass these in the glucose `ReadingTile` call in `SubjectSummaryCard`:
```kotlin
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
```

Also pass `noteSnippet` for the BP tile:
```kotlin
noteSnippet = summary.latestBp?.note?.takeIf { it.isNotBlank() }?.take(40),
```

Add private helper in `DashboardScreen.kt`:
```kotlin
private fun mealContextLabel(key: String): String = when (key) {
    "fasting"   -> "Fasting"
    "pre_meal"  -> "Pre-meal"
    "post_meal" -> "Post-meal"
    "random"    -> "Random"
    "bedtime"   -> "Bedtime"
    else        -> key
}
```

**Acceptance:**
- Dashboard glucose tile shows "Fasting" or "Post-meal" subtitle below the clinical badge.
- A glucose reading of 115 mg/dL Post-Meal shows "Normal" (ADA 2h post-meal threshold < 140). Same value as Fasting shows "Elevated" (ADA fasting threshold: Elevated 100–125). Clinical badge is now context-correct.
- Dashboard BP tile shows first 40 chars of note if one exists.
- ReadingHistoryScreen GlucoseReadingCard shows correct clinical badge for the actual meal context.

---

## Notes Field Status

Notes are **fully implemented** end-to-end. No new ticket required. Summary:

- Entry screens: `BpEntryScreen.kt:132`, `GlucoseEntryScreen.kt:121` — OutlinedTextField, maxLines = 3
- ViewModels: `BpEntryViewModel.kt:19,49,78`, `GlucoseEntryViewModel.kt:16,38,63` — `note` in state, passed to `repo.add()`
- Room entities: `note` column in both entities; stored with `syncStatus = PENDING`
- SyncWorker: `SyncWorker.kt:90,117` — `note = bp.note` and `note = g.note` passed to API
- ReadingCard: `ReadingCard.kt:116–119, 196–199` — note text displayed when non-null
- Remaining gap: note text is not visible on the Dashboard ReadingTile — addressed by S3-10 (`noteSnippet` parameter).

---

## What Is NOT in Sprint 3

These gaps exist but are deferred — they don't block the Journey 1 golden path:
- Edit/delete a reading (no DAOs or ViewModels exist for it)
- Photo capture wired to entry forms (`PhotoCaptureFAB.kt` exists but is unused)
- Family multi-device real-time push (Firebase Messaging would be a separate sprint)
- Pagination / infinite scroll on ReadingHistoryScreen (server limit of 50/200 is acceptable for MVP)
- CORS configuration for future web client (TD-06 from ARCHITECTURE.md)
- Pre-meal glucose clinical reference ranges (ADA 2024 pre-meal target is < 130 mg/dL; deferred to avoid over-engineering the classification)
