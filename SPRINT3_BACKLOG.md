# FamilyHealth — Sprint 3 Backlog

**Author:** Architect  
**Date:** 2026-12-06  
**Sprint goal:** Journey 1 complete end-to-end — a user can log readings offline, sync them to a plain-Postgres backend, see them on the family dashboard, and restore them on a fresh install.  
**Deadline:** 2026-12-13 (7 days)  
**Design principle:** individual-first; family is an add-on; plain Postgres (no TimescaleDB) for MVP.

---

## Journey 1 Scope

> Manual Health Logging → Offline-first entry (BP + Glucose) → SyncWorker uploads to backend → Family Dashboard shows latest readings → Reading History shows full list → Trends screen shows charts.

---

## Gap Analysis

### A. Android — Manual Logging

| Item | File(s) | Status |
|------|---------|--------|
| BpEntryScreen + ViewModel | `ui/entry/bp/BpEntryScreen.kt`, `BpEntryViewModel.kt` | EXISTS — form complete, validates ranges, offline save, enqueues sync |
| GlucoseEntryScreen + ViewModel | `ui/entry/glucose/GlucoseEntryScreen.kt`, `GlucoseEntryViewModel.kt` | EXISTS — meal context, clinical ranges |
| BpReadingEntity, GlucoseReadingEntity | `data/local/entity/` | EXISTS — syncStatus, syncId, all clinical fields |
| BpReadingDao, GlucoseReadingDao | `data/local/dao/` | EXISTS — insert, getPending(), observeForSubject(), updateSyncStatus() |
| BpRepository, GlucoseRepository | `data/repository/` | EXISTS — save locally, enqueue WorkManager one-time sync |
| Edit/delete a reading | (none) | **MISSING** — no UPDATE/DELETE in DAOs or ViewModels; not blocking MVP |
| Photo capture in entry flow | `ui/common/PhotoCaptureFAB.kt` | **MISSING** — composable exists but is not wired into BpEntryScreen or GlucoseEntryScreen; not blocking MVP |

**Journey 1 gap:** None blocking. Logging and local persistence work.

---

### B. Android — Family Dashboard

| Item | File(s) | Status |
|------|---------|--------|
| DashboardScreen | `ui/dashboard/DashboardScreen.kt` | EXISTS — subject cards, latest BP/glucose tiles, clinical badges, action buttons |
| DashboardViewModel | `ui/dashboard/DashboardViewModel.kt` | EXISTS — combines Room flows; correct for offline-first |
| SubjectSummaryCard | `ui/dashboard/DashboardScreen.kt` | EXISTS — name, relation, avatar initials, reading tiles |
| ReadingHistoryScreen + ViewModel | `ui/history/` | EXISTS — date-grouped lists, tabs for BP/Glucose, reads from local Room |
| Pull-to-refresh on dashboard | — | **MISSING** — no way to refresh from server; stale on second device |
| Server→device restore on login | — | **MISSING** — fresh install shows empty; SubjectRepository and BpRepository have no fetch path |
| Individual mode empty state copy | `ui/dashboard/DashboardScreen.kt:111–125` | **NEEDS CHANGE** — hardcoded "No family members yet" for individual users too |
| Family multi-device sync (pull family data) | — | **MISSING** — DashboardViewModel reads Room only; a second family member's readings never appear without a downstream sync |

---

### C. Android — Sync

| Item | File(s) | Status |
|------|---------|--------|
| SyncWorker | `data/sync/SyncWorker.kt` | EXISTS — uploads PENDING subjects→bp→glucose in FK order; 409 = success; exponential backoff retry |
| One-time sync on write | `BpRepository.kt:50`, `GlucoseRepository.kt` | EXISTS — enqueues REPLACE policy on each add() |
| AuthTokenInterceptor | `data/remote/interceptor/AuthTokenInterceptor.kt` | EXISTS — attaches Firebase ID token |
| SyncStatusBadge | `ui/common/SyncStatusBadge.kt` | EXISTS — displayed in ReadingCard |
| Periodic sync for PENDING records | — | **MISSING** — PENDING records stuck with no retry until next write |
| WORK_NAME policy inconsistency | `BpRepository.kt:50` vs `SubjectRepository.kt:68` | **NEEDS CHANGE** — BpRepository uses `REPLACE`, SubjectRepository uses `KEEP`; can cancel an in-flight sync |
| Downstream sync (server → Room) | — | **MISSING** — no GET path in repositories; FamilyHealthApi has no GET subjects/bp/glucose Retrofit calls |

---

### D. Backend — Logging Endpoints

| Item | File(s) | Status |
|------|---------|--------|
| POST /bp | `bp/bp.controller.ts`, `bp/bp.service.ts` | EXISTS — syncId idempotency, ownership check |
| POST /glucose | `glucose/glucose.controller.ts`, `glucose/glucose.service.ts` | EXISTS — same |
| POST /subjects | `subjects/subjects.controller.ts` | EXISTS |
| GET /bp/:subjectId | `bp/bp.controller.ts:34` | EXISTS — returns last 50 |
| GET /glucose/:subjectId | `glucose/glucose.controller.ts:34` | EXISTS — returns last 50 |
| GET /subjects | `subjects/subjects.controller.ts:24` | EXISTS |
| GET endpoints in Android Retrofit interface | `data/remote/api/FamilyHealthApi.kt` | **MISSING** — only POST endpoints + Trends GET; `GET /subjects`, `GET /bp/:subjectId`, `GET /glucose/:subjectId` are absent from the Retrofit interface |
| Pagination on GET /bp/:subjectId | `bp/bp.controller.ts:34` | **MISSING** — fixed limit of 50, no cursor/offset for restoring large history |

---

### E. Backend — Trends (CRITICAL — blocked on plain Postgres)

| Item | File(s) | Status |
|------|---------|--------|
| GET /trends/bp/:subjectId?range=week | `trends/trends.service.ts:64–85` | EXISTS — raw query on bp_readings; works on plain Postgres |
| GET /trends/glucose/:subjectId?range=week | `trends/trends.service.ts:146–163` | EXISTS — raw query on glucose_readings; works on plain Postgres |
| GET /trends/bp?range=month/quarter/year | `trends/trends.service.ts:98–136` | **BROKEN** — queries `bp_daily` continuous aggregate (TimescaleDB-only); returns error on plain Postgres |
| GET /trends/glucose?range=month/quarter/year | `trends/trends.service.ts:174–207` | **BROKEN** — queries `glucose_daily` continuous aggregate (TimescaleDB-only) |
| bp_daily materialized view | migration 004 | **BROKEN** — `CREATE MATERIALIZED VIEW WITH (timescaledb.continuous)` fails on plain Postgres |
| glucose_daily materialized view | migration 005 | **BROKEN** — same |

---

### F. Backend — Database Migrations (CRITICAL — prevents any cloud deploy)

| Item | File(s) | Status |
|------|---------|--------|
| Plain CREATE TABLE for bp_readings | `migrations/004-create-bp-readings.ts` | **BROKEN** — calls `create_hypertable`, `add_continuous_aggregate_policy`, `add_compression_policy` — all TimescaleDB-only; migration fails on plain Postgres |
| Plain CREATE TABLE for glucose_readings | `migrations/005-create-glucose-readings.ts` | **BROKEN** — same set of TimescaleDB calls |
| Composite unique index vs entity declaration | `migrations/004`, `bp/entities/bp-reading.entity.ts:49` | **INCONSISTENT** — migration creates `UNIQUE(sync_id, ts)` composite; TypeORM entity declares `unique: true` on `sync_id` alone; after moving to plain Postgres the migration should create a simple `UNIQUE(sync_id)` partial index |
| docker-compose.yml DB image | `backend/docker-compose.yml:3` | **NEEDS CHANGE** — `timescale/timescaledb:latest-pg15` must become `postgres:15-alpine` |
| docker-compose.prod.yml DB image | `backend/docker-compose.prod.yml` | **NEEDS CHANGE** — same image change required |

---

## Sprint 3 Tickets

> Format matches DELIVERY_PHASES.md. All tickets are DISCOVERY status until Owner approves.

| ID | Title | Priority | Agent | Validator | Status | Rationale |
|----|-------|----------|-------|-----------|--------|-----------|
| S3-01 | Replace TimescaleDB migrations with plain Postgres DDL | CRITICAL | Backend Engineer | Cloud SRE | backlog | Migrations 004 + 005 fail on plain Postgres; docker-compose image must change; entire backend deploy is blocked without this |
| S3-02 | Rewrite TrendsService month/quarter/year queries for plain Postgres | CRITICAL | Backend Engineer | Architect | backlog | TrendsService queries bp_daily and glucose_daily caggs which don't exist on plain Postgres; Trends screen shows nothing beyond week range |
| S3-03 | Add GET subject/bp/glucose endpoints to FamilyHealthApi + downstream seed on login | HIGH | Android Developer | Architect | backlog | No server→device restore path; reinstalling the app loses all data; GET endpoints exist on backend but are absent from Retrofit interface |
| S3-04 | Add periodic WorkManager sync + fix WORK_NAME policy inconsistency | HIGH | Android Developer | Architect | backlog | PENDING records stuck with no retry until next write; BpRepository (REPLACE) vs SubjectRepository (KEEP) policy mismatch can cancel in-flight sync |
| S3-05 | Individual mode empty state copy in DashboardScreen | LOW | UI/UX Engineer | Architect | backlog | Hardcoded "No family members yet" is wrong for individual-mode users who have no family |

---

## Ticket Detail

### S3-01 — Replace TimescaleDB migrations with plain Postgres DDL

**Files to change:**
- `backend/src/migrations/004-create-bp-readings.ts`
- `backend/src/migrations/005-create-glucose-readings.ts`
- `backend/docker-compose.yml` (line 3: DB image)
- `backend/docker-compose.prod.yml` (DB image)

**What to do:**

Migration 004 up():
1. Keep the plain `CREATE TABLE IF NOT EXISTS bp_readings (...)` DDL unchanged.
2. Remove all TimescaleDB calls: `create_hypertable`, `CREATE MATERIALIZED VIEW WITH (timescaledb.continuous)`, `add_continuous_aggregate_policy`, `ALTER TABLE ... SET (timescaledb.compress ...)`, `add_compression_policy`.
3. Keep `CREATE INDEX IF NOT EXISTS idx_bp_subject_ts ON bp_readings(subject_id, ts DESC)`.
4. Replace the composite `CREATE UNIQUE INDEX ... ON bp_readings(sync_id, ts)` with:
   ```sql
   CREATE UNIQUE INDEX IF NOT EXISTS idx_bp_sync_id
     ON bp_readings(sync_id) WHERE sync_id IS NOT NULL
   ```
   This matches the TypeORM entity's `unique: true` on `sync_id`.
5. Add `PRIMARY KEY (id)` to the CREATE TABLE (currently missing).
6. Migration 004 down(): just `DROP TABLE IF EXISTS bp_readings CASCADE`.

Migration 005 up():
- Same pattern for `glucose_readings`.
- Keep the `CHECK` constraint on `meal_context`.
- Replace composite unique on `(sync_id, ts)` with simple unique on `sync_id` where not null.
- Add `PRIMARY KEY (id)`.
- Migration 005 down(): `DROP TABLE IF EXISTS glucose_readings CASCADE`.

docker-compose.yml / docker-compose.prod.yml:
- Change `image: timescale/timescaledb:latest-pg15` → `image: postgres:15-alpine`.

**Acceptance:** `docker compose up` starts without error on a machine without TimescaleDB; migrations run to completion; `\dt` shows bp_readings and glucose_readings tables.

---

### S3-02 — Rewrite TrendsService month/quarter/year queries for plain Postgres

**Files to change:**
- `backend/src/trends/trends.service.ts`

**What to do:**

`getBpTrend()` month/quarter/year branch (lines 88–137):
- Remove the `UNION ALL` query that reads from `bp_daily`.
- Replace with a single raw query on `bp_readings` using `date_trunc('day', ts)` as the bucket:
  ```sql
  SELECT
    date_trunc('day', ts)::date       AS bucket,
    ROUND(AVG(systolic)::numeric, 1)  AS avg_systolic,
    MAX(systolic)                      AS max_systolic,
    MIN(systolic)                      AS min_systolic,
    ROUND(AVG(diastolic)::numeric, 1) AS avg_diastolic,
    MAX(diastolic)                     AS max_diastolic,
    MIN(diastolic)                     AS min_diastolic,
    ROUND(AVG(pulse)::numeric, 1)     AS avg_pulse,
    COUNT(*)                           AS reading_count
  FROM bp_readings
  WHERE subject_id = $1
    AND ts >= NOW() - $2::interval
  GROUP BY bucket
  ORDER BY bucket ASC
  ```
  Pass `[subjectId, interval]` as params. The existing `intervalMap` can be reused.

`getGlucoseTrend()` month/quarter/year branch (lines 164–207):
- Same pattern on `glucose_readings`, including `meal_context` in GROUP BY.

The week branch already uses raw queries on the base tables — leave those unchanged.

**Acceptance:** `GET /trends/bp/:id?range=month` returns data; no reference to `bp_daily` or `glucose_daily` anywhere in the service.

---

### S3-03 — Add GET endpoints to FamilyHealthApi + downstream seed on login

**Files to change:**
- `app/src/main/java/com/familyhealth/data/remote/api/FamilyHealthApi.kt`
- `app/src/main/java/com/familyhealth/data/remote/dto/ReadingDtos.kt` (add response DTOs)
- `app/src/main/java/com/familyhealth/data/repository/SubjectRepository.kt`
- `app/src/main/java/com/familyhealth/data/repository/BpRepository.kt`
- `app/src/main/java/com/familyhealth/data/repository/GlucoseRepository.kt`
- `app/src/main/java/com/familyhealth/ui/auth/LoginViewModel.kt` or `OnboardingViewModel.kt` (call seed after register/login)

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

`ReadingDtos.kt` — add `SubjectResponse`, `BpReadingResponse`, `GlucoseReadingResponse` data classes matching backend JSON (use `@SerializedName` for snake_case fields).

`SubjectRepository.kt` — add `suspend fun seedFromServer()`: call `getSubjects()`, for each subject upsert into local Room with `syncStatus = SYNCED` (use `OnConflictStrategy.IGNORE` so local PENDING records are not overwritten).

`BpRepository.kt` — add `suspend fun seedFromServer(subjectId: String)`: call `getBpReadings(subjectId)`, upsert into Room with `syncStatus = SYNCED`.

`GlucoseRepository.kt` — same for glucose.

`LoginViewModel.kt` / `OnboardingViewModel.kt` — after a successful login (existing user) or register, call `subjectRepo.seedFromServer()` and for each returned subject call `bpRepo.seedFromServer(subjectId)` and `glucoseRepo.seedFromServer(subjectId)`. Run as a background coroutine so it does not block the UI transition to Dashboard.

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

`FamilyHealthApp.kt` — in `onCreate()`, after Hilt init:
```kotlin
WorkManager.getInstance(this).enqueueUniquePeriodicWork(
    SyncWorker.PERIODIC_WORK_NAME,
    ExistingPeriodicWorkPolicy.KEEP,
    SyncWorker.buildPeriodicRequest(),
)
```
Add `const val PERIODIC_WORK_NAME = "SyncWorkerPeriodic"` to the companion.

Policy inconsistency fix:
- `BpRepository.kt` line 50: change `ExistingWorkPolicy.REPLACE` → `ExistingWorkPolicy.KEEP` so an in-progress sync is not cancelled when a second reading is saved quickly.

**Acceptance:** Force-stop app, add a BP reading in airplane mode, restore network; reading syncs within 15 minutes without opening the app again.

---

### S3-05 — Individual mode empty state copy in DashboardScreen

**Files to change:**
- `app/src/main/java/com/familyhealth/ui/dashboard/DashboardScreen.kt`

**What to do:**

Lines 111–125 in `DashboardScreen.kt`, inside `state.summaries.isEmpty()` branch:

Change `EmptyState` message and CTA from the hardcoded "No family members yet. Tap + to add the first profile." / "Add Member" to be conditional on `state.isIndividual`:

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

## What Is NOT in Sprint 3

These gaps exist but are deferred — they don't block the Journey 1 golden path:
- Edit/delete a reading (no DAOs or ViewModels exist for it; not needed for logging + viewing)
- Photo capture wired to entry forms (`PhotoCaptureFAB.kt` exists but is unused)
- Family multi-device real-time push (Firebase Messaging would be a separate sprint)
- Pagination / infinite scroll on ReadingHistoryScreen (50-reading server limit is acceptable for MVP)
- CORS configuration for future web client (TD-06 from ARCHITECTURE.md)
