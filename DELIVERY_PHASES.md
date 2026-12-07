# FamilyHealth — Delivery Backlog

## Current Sprint: SPRINT 3 BUILD — VALIDATION CATCH-UP
**Reconciled to base `6043cf7` on 2026-12-07 by Process Improvement Manager.** Every status below was taken from git history and comms-log evidence, not from earlier copies of this board. Three agent status writes (S3-03, S3-04, S3-07) and the whole Sprint 2 section had been lost in merges.
**Goal:** Journey 1 (manual logging, family dashboard, sync). All S3 code is already on base. None of it has been validated, and none went through staging or the Law 1b integration test (no Gradle build on record).
**Agents active:** Architect (validator for every `merged-unvalidated` row)
**Owner approval for S3-06..S3-10:** NOT RECORDED. comms-log 2026-12-06 line 51 asks for it and no reply is logged. Owner to confirm.
**Gate:** No new build work until every `merged-unvalidated` row is moved to done or rejected.

## Workflow
```
Discovery → Design/Plan → Build → Validate → Done
```
- Architect + SRE produce BACKLOG.md and INFRA_PLAN.md
- Owner approves backlog (this becomes the real ticket list)
- Build agents pick tickets from approved backlog
- A different agent validates each ticket (see cross-validation matrix)
- Chief of Staff marks tickets done or rejected

## Cross-Validation Matrix
| Who Codes | Who Validates |
|-----------|--------------|
| UI/UX | Architect reviews code, QE tests (Owner runs emulator) |
| Android Dev | Architect reviews code, QE tests (Owner runs emulator) |
| Backend | Cloud SRE validates deploy, Architect reviews code |
| Cloud SRE | Backend verifies it works |
| Release | Architect reviews compliance docs |

Nobody marks their own work complete.

## Ticket States
- **backlog** — approved but not started
- **active** — agent is working on it
- **review** — code done, waiting for validator
- **merged-unvalidated** — code is already on base but skipped validation and/or the Law 1b integration test. Validator reviews it in place.
- **rejected** — validator found issues, back to agent
- **done** — validated and merged

## Discovery Sprint Tickets

| ID | Ticket | Agent | Validator | Status | Notes |
|----|--------|-------|-----------|--------|-------|
| D-01 | Codebase architecture audit | Architect | Owner | done | ARCHITECTURE.md committed 4fe85c7 |
| D-02 | Write ARCHITECTURE.md | Architect | Owner | done | System diagram, module graph, tech debt |
| D-03 | Dependency vulnerability scan | Architect | Owner | done | 2 critical, 4 medium, 4 minor found |
| D-04 | Free-tier cloud research | Cloud SRE | Owner | done | Railway Free chosen |
| D-05 | Write INFRA_PLAN.md | Cloud SRE | Owner | done | INFRA_PLAN.md committed c134208 |
| D-06 | Firebase prod config audit | Cloud SRE | Owner | done | 6 Owner console checks listed |

## Pre-Discovery Work (done before governance)

| ID | Ticket | Agent | Validator | Status | Notes |
|----|--------|-------|-----------|--------|-------|
| P-01 | Backend health endpoint | Backend | Architect | merged-unvalidated | No validation in any comms-log |
| P-02 | Docker hardening | Backend | Cloud SRE | merged-unvalidated | No validation in any comms-log |
| P-03 | Privacy policy draft | Release | Architect | merged-unvalidated | No validation in any comms-log |
| P-04 | Medical disclaimer draft | Release | Architect | merged-unvalidated | No validation in any comms-log |

## Build Sprint 1 — COMPLETE — Approved by Owner 2026-12-05

| ID | Ticket | Agent | Validator | Status | Notes |
|----|--------|-------|-----------|--------|-------|
| B-01 | Pin TypeORM to 0.3.x, verify build | Backend | Cloud SRE | done | 72bf005 via e4b5bb1. Approved by CoS, not Cloud SRE (comms 2026-12-05 line 172). Status lost in d35ce20, restored 2026-12-07 |
| B-02 | Fix SQL injection in TrendsService | Backend | Architect | done | APPROVED 2026-12-05; enum + $2::interval parameterised |
| B-03 | Room migration strategy v1→v2 | Android Dev | Architect | done | APPROVED 2026-12-05; MIGRATION_1_2 + syncStatus indexes |
| B-04 | Replace firebaseUid with displayName in invites | Backend | Architect | done | APPROVED 2026-12-05; migration 008 + inviter.displayName |
| B-05 | Add @nestjs/throttler to invite endpoints | Backend | Architect | done | APPROVED 2026-12-05; 5–10/min limits on auth + invite |
| B-06 | Add explicit OkHttp timeouts | Android Dev | Architect | done | APPROVED 2026-12-05; 30s connect/read/write |
| B-07 | Add ViewModel unit tests (BpEntry, GlucoseEntry) | Android Dev | Architect | done | APPROVED 2026-12-05; 3 tests each, mockito + coroutines-test |
| B-08 | Add backend integration tests (auth + invites) | Backend | Cloud SRE | done | 7605b01 via e4b5bb1. Approved by CoS, not Cloud SRE (comms 2026-12-05 line 172). Status lost in d35ce20, restored 2026-12-07 |

## Build Sprint 2 — Cloud Deploy + UI — Approved by Owner 2026-12-05

> Section deleted from this board by d35ce20 (S3-05 commit) and restored 2026-12-07. The last CoS ruling is f884582: B-12..B-14 reached base before the merge gate existed.

| ID | Ticket | Agent | Validator | Status | Notes |
|----|--------|-------|-----------|--------|-------|
| B-09 | Railway: create TimescaleDB service | Cloud SRE | Backend | merged-unvalidated | Config fe7cec0 via fe3dd05. DB is live: 8 migrations ran on Railway (comms 2026-12-06 19:00). No validator on record |
| B-10 | Railway: deploy backend Dockerfile, wire env vars | Cloud SRE | Backend | merged-unvalidated | API is live: Railway GET /health 200 (comms 2026-12-06 19:00). No validator on record |
| B-11 | Run migrations on Railway DB, verify health endpoint | Backend | Cloud SRE | review | Done by Cloud SRE under SRE-01, not by Backend. Law 1b ran on local compose, not Railway. Backend Engineer should validate, since Cloud SRE did the work |
| B-12 | Android: switch API_BASE_URL to Railway + build config | Android Dev | Architect | merged-unvalidated | dc74cde. Railway URL changed again in untracked 6043cf7 (see X-03) |
| B-13 | Add CORS config to backend | Backend | Architect | merged-unvalidated | f3198dc |
| B-14 | UI audit: apply HEALTH_UI_GUIDELINES | UI/UX | Architect | merged-unvalidated | 7704dfd |
| B-15 | Firebase console hardening (Owner manual checks) | Owner | Cloud SRE | backlog | 6 checks from INFRA_PLAN.md. Second emulator SHA-1 still open. Owner to report |
| B-16 | Smoke test: register → add reading → sync → verify in prod DB | Backend | Architect | backlog | UNBLOCKED: Railway is live (B-09/B-10) |

## Untracked Commits on Base

> These commits went straight to base with no ticket, so they break Law 1. CoS to attach each one to a ticket or log Owner sign-off.

| ID | Commit | What | Gap |
|----|--------|------|-----|
| X-01 | 12ef55b | backend/src/app.module.ts: remove duplicate AppController import | No ticket, no staging, no Law 1b |
| X-02 | ce28cf5 | Role files + CONSTITUTION.md Laws 9–10 | Law 3 says only the Owner may modify CONSTITUTION.md. Owner to confirm authorship |
| X-03 | 6043cf7 | app/proguard-rules.pro + Railway URL in app/build.gradle.kts | No ticket. No Gradle build on record |

## Sprint 3 Tickets

> S3-01 and S3-02 DROPPED per Owner correction 2026-12-06: TimescaleDB stays. It is free, deliberate, and migrations 004+005 work. Trends for all ranges work correctly with the existing caggs.

| ID | Ticket | Agent | Validator | Status | Notes |
|----|--------|-------|-----------|--------|-------|
| S3-03 | Add GET endpoints to FamilyHealthApi + downstream seed on login | Android Developer | Architect | merged-unvalidated | 7cb9150 via a975d93, merged straight to base. Agent set review in 6a73d74; merge 8a0d401 reset it to backlog |
| S3-04 | Add periodic WorkManager sync + fix WORK_NAME policy inconsistency | Android Developer | Architect | merged-unvalidated | 6a73d74 via a975d93, merged straight to base. Agent set review; merge 8a0d401 reset it to backlog |
| S3-05 | Individual mode empty state copy in DashboardScreen | UI/UX Engineer | Architect | merged-unvalidated | d35ce20 via 8a0d401. Person icon + individual copy; isIndividual preservation fix |
| S3-06 | Family dashboard individual-first screen pass | UI/UX Engineer | Architect | merged-unvalidated | dfc2f78 via 8a0d401. INCOMPLETE: pull-to-refresh is still a stub (DashboardViewModel.kt:52, "seedFromServer() calls go here once S3-03 is merged") even though S3-03 is merged |
| S3-07 | Backend: add meal-context filter to GET /trends/glucose | Backend Engineer | Architect | merged-unvalidated | b24b78a, committed straight to base with no branch. Agent set review; merge 8a0d401 reset it to backlog. Review request logged 2026-12-06 15:08 |
| S3-08 | Android: glucose meal-context filter chip in TrendsScreen | UI/UX Engineer | Architect | merged-unvalidated | 42df6db via 8a0d401. Depends on S3-07 (also unvalidated). This commit also deleted the UI/UX 15:03 and 15:08 entries from comms-log 2026-12-06 |
| S3-09 | Fasting/Post-Meal primary toggle in GlucoseEntryScreen | UI/UX Engineer | Architect | merged-unvalidated | 7daff72 via 8a0d401 |
| S3-10 | Reading type labels: glucose context in dashboard tile + meal-aware clinical classification | UI/UX Engineer | Architect | merged-unvalidated | b3423bd via 8a0d401. CLINICAL DEFECT: only `post_meal` gets post-meal cut-offs. `random`, `bedtime` and `pre_meal` fall through to fasting cut-offs (ClinicalColors.kt:58–80), so a random 150 mg/dL shows "High". See S3-11 |
| S3-11 | Glucose classification for random and bedtime readings | UI/UX Engineer | Architect | backlog | Owner directive 2026-12-07: "fix glucose thresholds". ADA's random-glucose diagnostic cut-off is ≥200 mg/dL, so fasting cut-offs (≥126 = High) over-alarm. ADA has no diagnostic cut-off for bedtime, and pre-meal cut-offs need confirming. BLOCKED until Owner/Architect pick the bedtime and pre-meal values (Law 7). Also update the legend in ReadingHistoryScreen.kt (~line 270) |

## Cloud SRE — Railway Deployment Tickets

| ID | Ticket | Agent | Validator | Status | Notes |
|----|--------|-------|-----------|--------|-------|
| SRE-01 | Fix Dockerfile migration step + IaC manifest | Cloud SRE | Backend Engineer | done | e60bc47 via staging 4644283. Law 1b PASS 2026-12-06: Nest started, GET /health 200, migrations no pending on dev compose and on the production CMD |

## Iteration Log
| # | Ticket | Agent | Validator | Result | Tokens | Duration | Notes |
|---|--------|-------|-----------|--------|--------|----------|-------|
| 1 | B-02 | Backend | Architect | APPROVED | — | — | enum validation + parameterised interval |
| 2 | B-03 | Android Dev | Architect | APPROVED | — | — | explicit migration, 3 indexes |
| 3 | B-04 | Backend | Architect | APPROVED | — | — | migration 008 + displayName |
| 4 | B-05 | Backend | Architect | APPROVED | — | — | throttler guard on auth + invite |
| 5 | B-06 | Android Dev | Architect | APPROVED | — | — | 30s OkHttp timeouts |
| 6 | B-07 | Android Dev | Architect | APPROVED | — | — | 6 ViewModel unit tests |
| 7 | SRE-01 | Cloud SRE | Chief of Staff | PASS | — | — | Law 1b on staging 4644283, then fast-forward to base |
