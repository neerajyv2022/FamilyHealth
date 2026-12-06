# FamilyHealth — Delivery Backlog

## Current Sprint: SPRINT 3 DISCOVERY
**Goal:** Gap analysis for Journey 1 (Manual Health Logging + Family Dashboard + Sync). Produce justified backlog for Owner approval.
**Agents active:** Architect
**Previous sprint:** Build Sprint 1 — in progress (B-01, B-08 still backlog; B-02 through B-07 done).
**Discovery started:** 2026-12-06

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
| P-01 | Backend health endpoint | Backend | Architect | done | needs validation |
| P-02 | Docker hardening | Backend | Cloud SRE | done | needs validation |
| P-03 | Privacy policy draft | Release | Architect | done | needs validation |
| P-04 | Medical disclaimer draft | Release | Architect | done | needs validation |

## Build Sprint 1 — Approved by Owner 2026-12-05

| ID | Ticket | Agent | Validator | Status | Notes |
|----|--------|-------|-----------|--------|-------|
| B-01 | Pin TypeORM to 0.3.x, verify build | Backend | Cloud SRE | backlog | CRITICAL — Docker build likely broken |
| B-02 | Fix SQL injection in TrendsService | Backend | Architect | done | APPROVED 2026-12-05; enum + $2::interval parameterised |
| B-03 | Room migration strategy v1→v2 | Android Dev | Architect | done | APPROVED 2026-12-05; MIGRATION_1_2 + syncStatus indexes |
| B-04 | Replace firebaseUid with displayName in invites | Backend | Architect | done | APPROVED 2026-12-05; migration 008 + inviter.displayName |
| B-05 | Add @nestjs/throttler to invite endpoints | Backend | Architect | done | APPROVED 2026-12-05; 5–10/min limits on auth + invite |
| B-06 | Add explicit OkHttp timeouts | Android Dev | Architect | done | APPROVED 2026-12-05; 30s connect/read/write |
| B-07 | Add ViewModel unit tests (BpEntry, GlucoseEntry) | Android Dev | Architect | done | APPROVED 2026-12-05; 3 tests each, mockito + coroutines-test |
| B-08 | Add backend integration tests (auth + invites) | Backend | Cloud SRE | backlog | MEDIUM — minimal test coverage |

## Sprint 3 Discovery Tickets

> S3-01 and S3-02 DROPPED per Owner correction 2026-12-06: TimescaleDB stays. It is free, deliberate, and migrations 004+005 work. Trends for all ranges work correctly with the existing caggs.

| ID | Ticket | Agent | Validator | Status | Notes |
|----|--------|-------|-----------|--------|-------|
| S3-03 | Add GET endpoints to FamilyHealthApi + downstream seed on login | Android Developer | Architect | backlog | HIGH — no server→device restore; GET endpoints exist on backend but absent from Retrofit interface |
| S3-04 | Add periodic WorkManager sync + fix WORK_NAME policy inconsistency | Android Developer | Architect | backlog | HIGH — PENDING records stuck; BpRepository REPLACE vs SubjectRepository KEEP can cancel in-flight sync |
| S3-05 | Individual mode empty state copy in DashboardScreen | UI/UX Engineer | Architect | review | d35ce20 — Person icon + individual copy; ViewModel isIndividual preservation fix |
| S3-06 | Family dashboard individual-first screen pass | UI/UX Engineer | Architect | review | dfc2f78 — title adapts; invite/manage hidden for individual; PullToRefreshBox wired |
| S3-07 | Backend: add meal-context filter to GET /trends/glucose | Backend Engineer | Architect | backlog | MEDIUM — glucose trends mix all meal contexts; clinically misleading |
| S3-08 | Android: glucose meal-context filter chip in TrendsScreen | UI/UX Engineer | Architect | review | FilterChip row All/Fasting/Post-Meal above glucose chart; ViewModel glucoseMealFilter state + setGlucoseMealFilter; API mealContext param |
| S3-09 | Fasting/Post-Meal primary toggle in GlucoseEntryScreen | UI/UX Engineer | Architect | review | 7daff72 — SegmentedButton Fasting/Post-Meal + secondary chips for other contexts |
| S3-10 | Reading type labels: glucose context in dashboard tile + meal-aware clinical classification | UI/UX Engineer | Architect | review | b3423bd — meal-aware glucoseColor/glucoseLabel; subtitle + note on dashboard tile |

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
