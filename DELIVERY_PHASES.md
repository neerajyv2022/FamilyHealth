# FamilyHealth — Delivery Backlog

## Current Sprint: BUILD SPRINT 1 — COMPLETE
**Goal:** Fix critical issues and harden the codebase for production.
**Agents active:** Backend Engineer, Android Developer, Chief of Staff
**Previous sprint:** Discovery — COMPLETE, approved by Owner 2026-12-05.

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
| B-01 | Pin TypeORM to 0.3.x, verify build | Backend | Cloud SRE | done | 72bf005 — validated: ^0.3.21 pinned, build passes |
| B-02 | Fix SQL injection in TrendsService | Backend | Architect | done | f3dab80 — APPROVED by Architect (59bfab5) |
| B-03 | Room migration strategy v1→v2 | Android Dev | Architect | done | 5199545 — APPROVED by Architect (59bfab5) |
| B-04 | Replace firebaseUid with displayName in invites | Backend | Architect | done | 16ab270 — APPROVED by Architect (59bfab5) |
| B-05 | Add @nestjs/throttler to invite endpoints | Backend | Architect | done | 4757656 — APPROVED by Architect (59bfab5) |
| B-06 | Add explicit OkHttp timeouts | Android Dev | Architect | done | 8f40afc — APPROVED by Architect (59bfab5) |
| B-07 | Add ViewModel unit tests (BpEntry, GlucoseEntry) | Android Dev | Architect | done | 7488f69 — APPROVED by Architect (59bfab5) |
| B-08 | Add backend integration tests (auth + invites) | Backend | Cloud SRE | done | 7605b01 — validated: 159-line e2e test, correct assertions |

## Iteration Log
| # | Ticket | Agent | Validator | Result | Tokens | Duration | Notes |
|---|--------|-------|-----------|--------|--------|----------|-------|
| 1 | B-01 | Backend (Codex) | Cloud SRE → Chief of Staff | APPROVED | — | ~2h | SRE got stuck; CoS validated manually |
| 2 | B-02 | Backend (Codex) | Architect (Claude) | APPROVED | — | ~2h | Commit 59bfab5 |
| 3 | B-03 | Android Dev (Codex) | Architect (Claude) | APPROVED | — | ~2h | Commit 59bfab5 |
| 4 | B-04 | Backend (Codex) | Architect (Claude) | APPROVED | — | ~2h | Commit 59bfab5 |
| 5 | B-05 | Backend (Codex) | Architect (Claude) | APPROVED | — | ~2h | Commit 59bfab5 |
| 6 | B-06 | Android Dev (Codex) | Architect (Claude) | APPROVED | — | ~2h | Commit 59bfab5 |
| 7 | B-07 | Android Dev (Codex) | Architect (Claude) | APPROVED | — | ~2h | Commit 59bfab5 |
| 8 | B-08 | Backend (Codex) | Cloud SRE → Chief of Staff | APPROVED | — | ~2h | SRE got stuck; CoS validated manually |
