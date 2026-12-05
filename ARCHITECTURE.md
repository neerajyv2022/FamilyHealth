# FamilyHealth — Architecture

**Author:** Architect agent  
**Date:** 2026-12-05  
**Covers:** D-01 (codebase audit) · D-02 (architecture document) · D-03 (dependency scan)

---

## 1. System Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                        Android App                              │
│  Jetpack Compose UI  ──  ViewModel  ──  Repository              │
│         ↑                                   │                   │
│    LiveData/Flow                        Room DB (local)         │
│                                              │                  │
│                                       WorkManager               │
│                                       SyncWorker                │
│                                              │  HTTPS           │
└──────────────────────────────────────────────┼─────────────────┘
                                               │
                                    Firebase ID Token (Bearer)
                                               │
                              ┌────────────────▼────────────────┐
                              │      NestJS API (Node 22)        │
                              │   ValidationPipe · Swagger       │
                              │                                  │
                              │  FirebaseTokenGuard              │
                              │  FirebaseAuthGuard               │
                              │  HouseholdInterceptor            │
                              │                                  │
                              │  Auth · Subjects · BP · Glucose  │
                              │  Trends · Invites                │
                              └────────────────┬────────────────┘
                                               │  TypeORM
                              ┌────────────────▼────────────────┐
                              │  TimescaleDB (Postgres 15)       │
                              │  Hypertables: bp_readings        │
                              │              glucose_readings    │
                              │  Cont. aggregates: bp_daily      │
                              │                   glucose_daily  │
                              └─────────────────────────────────┘
                                               ▲
                              ┌────────────────┴────────────────┐
                              │  Firebase (Google Cloud)        │
                              │  · Auth (ID token issuance)     │
                              │  · Storage (photo uploads)      │
                              │  · Custom claims (household_id) │
                              └─────────────────────────────────┘
```

---

## 2. Android App — Module Graph

```
com.familyhealth
├── FamilyHealthApp            (Hilt @HiltAndroidApp)
├── ui/
│   ├── MainActivity           (single-activity host)
│   ├── NavGraph               (Compose Navigation, sealed Screen)
│   ├── auth/                  Login · Onboarding · JoinHousehold
│   ├── dashboard/             DashboardScreen + ViewModel
│   ├── entry/bp/              BpEntryScreen + ViewModel
│   ├── entry/glucose/         GlucoseEntryScreen + ViewModel
│   ├── history/               ReadingHistoryScreen + ViewModel
│   ├── subjects/              SubjectList · SubjectForm + ViewModels
│   ├── settings/              InviteScreen + ViewModel
│   ├── trends/                TrendsScreen · BpChart · GlucoseChart + ViewModel
│   ├── common/                ClinicalBadge · ReadingCard · SyncStatusBadge · …
│   └── theme/                 ClinicalColors · Theme
├── data/
│   ├── local/
│   │   ├── db/AppDatabase     (Room, v1, 3 entities)
│   │   ├── dao/               BpReadingDao · GlucoseReadingDao · SubjectDao
│   │   └── entity/            BpReadingEntity · GlucoseReadingEntity · SubjectEntity · SyncStatus
│   ├── remote/
│   │   ├── api/FamilyHealthApi  (Retrofit interface, 10 endpoints)
│   │   ├── dto/ReadingDtos      (request/response POJOs)
│   │   └── interceptor/AuthTokenInterceptor  (attaches Firebase ID token)
│   ├── repository/            BpRepository · GlucoseRepository · SubjectRepository · UserPreferencesRepository
│   └── sync/SyncWorker        (HiltWorker, CoroutineWorker)
├── di/
│   ├── DatabaseModule         (Room singleton)
│   ├── NetworkModule          (OkHttp + Retrofit singletons)
│   └── WorkManagerModule      (HiltWorkerFactory)
└── domain/model/Models.kt     (Subject · BpReading · GlucoseReading · MealContext)
```

---

## 3. Backend — Module Graph

```
AppModule
├── ConfigModule (global)
├── TypeOrmModule (Postgres, synchronize: false, autoLoadEntities)
├── AuthModule        → AuthController · AuthService · Household · User entities
├── SubjectsModule    → SubjectsController · SubjectsService · Subject entity
├── BpModule          → BpController · BpService · BpReading entity
├── GlucoseModule     → GlucoseController · GlucoseService · GlucoseReading entity
├── TrendsModule      → TrendsController · TrendsService (raw SQL + cagg queries)
└── InvitesModule     → InvitesController · InvitesService · HouseholdInvite entity

Cross-cutting
├── FirebaseTokenGuard   — verifies JWT, injects firebaseUid (used by /auth/register)
├── FirebaseAuthGuard    — verifies JWT + looks up DB user, injects user + householdId
├── HouseholdInterceptor — copies user.householdId → request.householdId
└── CurrentUser decorator
```

---

## 4. Database Schema (from migrations)

```
households        id(pk) · name · type(individual|family) · created_at
users             id(pk) · firebase_uid(unique) · household_id(fk) · role · created_at
subjects          id(pk) · household_id(fk) · name · dob · sex · relation · avatar_url · sync_id · created_at
bp_readings       id · subject_id(fk) · recorded_by_user_id(fk) · ts · systolic · diastolic · pulse · arm · position · source · photo_url · note · sync_id
                  → TimescaleDB hypertable (chunk: 1 month)
                  → Continuous aggregate: bp_daily (bucket by day)
                  → Compression after 30 days
glucose_readings  id · subject_id(fk) · recorded_by_user_id(fk) · ts · value_mgdl · meal_context · source · photo_url · note · sync_id
                  → TimescaleDB hypertable
                  → Continuous aggregate: glucose_daily
household_invites id · household_id(fk) · invited_by(fk) · token(unique 24-hex) · invitee_name · expires_at · accepted_at · accepted_by

Migration count: 7 (001–007). Migration 006 adds metrics table; 007 adds individual-mode invite columns.
```

---

## 5. Data Flow

### Write path (offline-first)
```
User input → ViewModel → Repository.save()
  → Room DB (syncStatus = PENDING)
  → SyncWorker (WorkManager, requires CONNECTED)
     Subjects first (FK dependency), then BP, then Glucose
     HTTP POST with Firebase Bearer token
     409 Conflict treated as success (idempotent sync via syncId)
  → Room DB (syncStatus = SYNCED | FAILED)
```

### Read path (trends)
```
TrendsScreen → TrendsViewModel → GET /trends/bp/:subjectId?range=
  → TrendsController → TrendsService
     range=week  → raw query on bp_readings (last 7 days)
     range=month|quarter|year → query bp_daily cagg + UNION ALL today's raw
  → JSON → Retrofit → ViewModel → Compose chart
```

### Auth flow
```
Firebase sign-in (email/password or Google) on Android
  → Firebase ID Token (1-hour TTL)
  → POST /auth/register (FirebaseTokenGuard — JWT only)
     → creates Household + User in PG
     → sets custom claim: household_id on Firebase token
  → All subsequent requests: FirebaseAuthGuard
     → verifyIdToken (checks revocation)
     → userRepo.findOne(firebaseUid)
     → injects user + householdId for ownership checks
```

---

## 6. Tech Stack Versions

### Android
| Component | Version | Status |
|-----------|---------|--------|
| AGP | 8.5.2 | Outdated (8.7.x current) |
| Kotlin | 2.0.21 | Current |
| Compose BOM | 2024.10.01 | Outdated (2025.x available) |
| Room | 2.6.1 | Current |
| Hilt | 2.52 | Current |
| Retrofit | 2.11.0 | Current |
| OkHttp | 4.12.0 | Current |
| Firebase BOM | 33.7.0 | Verify for CVEs |
| WorkManager | 2.9.1 | Current |
| CameraX | 1.3.4 | Minor update available (1.4.x) |
| Coil | 2.7.0 | Major update available (3.x) |
| Navigation | 2.8.4 | Current |

### Backend
| Component | Version | Status |
|-----------|---------|--------|
| Node.js | 22 (Alpine) | Current LTS |
| NestJS | ^11.0.1 | Current |
| TypeORM | ^1.0.0 | **CRITICAL — see §7** |
| firebase-admin | ^14.1.0 | Current |
| PostgreSQL | 15 (TimescaleDB) | Current |
| TypeScript | ^5.7.3 | Current |

---

## 7. Tech Debt & Critical Issues

### CRITICAL

**TD-01 — `typeorm: "^1.0.0"` likely non-installable**  
`backend/package.json:38` specifies `"typeorm": "^1.0.0"`. As of mid-2025, TypeORM's latest stable is `0.3.x`; a `1.0.0` release had not shipped. If `1.0.0` does not exist in the npm registry, `npm ci` will fail at build time, breaking Docker images and CI. **Action:** confirm installed version in `package-lock.json`; if unresolvable, pin to `"typeorm": "^0.3.21"`.

**TD-02 — SQL injection vector in TrendsService**  
`backend/src/trends/trends.service.ts:106,179` interpolates `interval` (derived from user-supplied `range` query param) directly into SQL strings:
```ts
AND bucket >= NOW() - INTERVAL '${interval}'
```
The current `intervalMap` lookup provides a whitelist, but the pattern bypasses parameterization entirely. If the guard or switch ever slips, this is injectable. **Action:** use PostgreSQL interval casting with a parameterized value, or validate `range` with a NestJS enum pipe before it enters the service.

### MEDIUM

**TD-03 — No Room migration strategy**  
`app/.../di/DatabaseModule.kt:26` calls `.addMigrations()` with zero arguments and uses `fallbackToDestructiveMigration()` in debug only. Any schema change in a release build will crash existing installations. Schema is at version 1; must define explicit migrations before any entity change.

**TD-04 — `inviterName` leaks Firebase UID**  
`backend/src/invites/invites.service.ts:63` returns `invite.inviter.firebaseUid` as `inviterName` in the preview response. Firebase UIDs are internal identifiers and should not be exposed. **Action:** store a display name on the User entity and return that instead.

**TD-05 — No rate limiting on invite token endpoint**  
`GET /invites/:token` and `POST /invites/:token/accept` are unauthenticated (pre-join flow). With a 24-hex token (96-bit entropy) brute-force is impractical but there is no throttle. **Action:** add `@nestjs/throttler` with a low rate on unauthenticated endpoints.

**TD-06 — No CORS policy configured**  
`backend/src/main.ts` does not call `app.enableCors()`. Not relevant to the Android app today, but any future web client will be blocked. **Action:** configure CORS with an explicit origin allowlist when a web client is added.

### MINOR

**TD-07 — OkHttp has no explicit timeouts**  
`app/.../di/NetworkModule.kt` builds OkHttpClient without `.callTimeout()`, `.connectTimeout()`, or `.readTimeout()`. Default OkHttp 4.x timeouts are 10s connect / 10s read / 10s write, but these should be explicit and tuned for a health app on mobile networks.

**TD-08 — `fallbackToDestructiveMigration` in debug**  
Acceptable for dev, but means a local developer's Room DB is silently wiped on schema changes. Worth noting in a developer README.

**TD-09 — No Android unit test files present**  
No `test/` or `androidTest/` Kotlin files found. ViewModels and repositories have zero test coverage. This is a build risk as the codebase grows.

**TD-10 — Backend test coverage is minimal**  
Only `app.controller.spec.ts` exists. No service-level or integration tests for auth, invites, or sync logic.

---

## 8. BACKLOG Recommendations (for Owner approval)

These are proposed build tickets derived from this audit. Owner must approve before any build agent picks them up.

| Proposed ID | Title | Priority | Rationale |
|-------------|-------|----------|-----------|
| B-01 | Pin TypeORM to 0.3.x and verify backend builds | Critical | TD-01: build may be broken |
| B-02 | Fix SQL injection risk in TrendsService | Critical | TD-02: security |
| B-03 | Implement Room migration for v1→v2 (add index on syncStatus) | High | TD-03: data safety |
| B-04 | Replace firebaseUid with displayName in invite preview | High | TD-04: data leak |
| B-05 | Add @nestjs/throttler to auth and invite endpoints | Medium | TD-05 |
| B-06 | Add explicit OkHttp timeouts | Low | TD-07 |
| B-07 | Add unit tests for ViewModels (BpEntry, GlucoseEntry) | Medium | TD-09 |
| B-08 | Add backend integration tests for auth + invites flow | Medium | TD-10 |
