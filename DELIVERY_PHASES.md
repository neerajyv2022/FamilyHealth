# FamilyHealth — Phased Delivery Plan

## Phase 1: Core Polish (MVP Ready)
**Goal:** App works end-to-end with polished UI, tested backend, and basic compliance docs.
**Target:** 2-3 days

| # | Deliverable | Owner | Status | Notes |
|---|------------|-------|--------|-------|
| 1.1 | Dashboard screen polished | UI/UX | pending | |
| 1.2 | Trends screen with working charts | UI/UX | pending | |
| 1.3 | History screen polished | UI/UX | pending | |
| 1.4 | ClinicalColors theme finalized | UI/UX | pending | |
| 1.5 | ReadingCard + SyncStatusBadge refined | UI/UX | pending | |
| 1.6 | Push notification setup (WorkManager) | Android Dev | pending | |
| 1.7 | CSV/PDF export for readings | Android Dev | pending | |
| 1.8 | Offline-first sync reliability | Android Dev | pending | |
| 1.9 | Backend unit tests (>60% coverage) | Backend | pending | |
| 1.10 | Backend e2e tests for all endpoints | Backend | pending | |
| 1.11 | Firebase auth guard hardened | Backend | pending | |
| 1.12 | Architecture review + ARCHITECTURE.md | Architect | pending | |
| 1.13 | Dependency audit (outdated/vulnerable) | Architect | pending | |
| 1.14 | Privacy Policy draft | Release | pending | |
| 1.15 | Medical disclaimer | Release | pending | |

**Phase 1 Gate:** App builds clean, all tests pass, privacy policy exists, architecture doc approved.

## Phase 2: Production Ready
**Goal:** Backend deployed, app signed, Play Store listing ready.
**Target:** 1-2 days after Phase 1

| # | Deliverable | Owner | Status | Notes |
|---|------------|-------|--------|-------|
| 2.1 | Free-tier cloud DB provisioned (Supabase/Neon/Railway) | Cloud SRE | pending | |
| 2.2 | Free-tier compute provisioned (Render/Railway/Fly.io) | Cloud SRE | pending | |
| 2.3 | Firebase Auth production config | Cloud SRE | pending | |
| 2.4 | Backend deployed to free-tier cloud | Cloud SRE | pending | |
| 2.5 | HTTPS + custom domain (if free) | Cloud SRE | pending | |
| 2.6 | Health check endpoint | Backend | pending | |
| 2.7 | API_BASE_URL switched to production | Backend | pending | |
| 2.8 | Multi-family member support working e2e | Android Dev | pending | |
| 2.9 | Release signing keystore configured | Release | pending | |
| 2.10 | Play Store listing copy | Release | pending | |
| 2.11 | Play Store compliance docs | Release | pending | |
| 2.12 | Hardcoded secrets/debug URLs removed | Release | pending | |
| 2.13 | Landing screen images | UI/UX | pending | |
| 2.14 | Architect sign-off on production readiness | Architect | pending | |

**Phase 2 Gate:** Backend live on free cloud, release APK builds, no secrets in code, architect approved.

## Phase 3: Ship
**Goal:** App submitted to Play Store.
**Target:** 1 day after Phase 2

| # | Deliverable | Owner | Status | Notes |
|---|------------|-------|--------|-------|
| 3.1 | Real device testing pass | ALL | pending | |
| 3.2 | AAB built (bundleRelease) | Release | pending | |
| 3.3 | Firebase release SHA-1 added | Release | pending | |
| 3.4 | Play Store content rating completed | Release | pending | |
| 3.5 | App icon + feature graphic + screenshots | UI/UX | pending | |
| 3.6 | Play Store submission | Release | pending | |

**Phase 3 Gate:** App live on Play Store.

## Progress Log
<!-- Work Manager updates this section -->
| Timestamp | Agent | Update |
|-----------|-------|--------|
| | | |
