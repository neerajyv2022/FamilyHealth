# FamilyHealth — Delivery Backlog

## Current Sprint: DISCOVERY
**Goal:** Architect + SRE audit the codebase and infra. Produce a justified backlog.
**Agents active:** Architect, Cloud SRE
**All other agents:** WAIT until discovery is approved by Owner.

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
| D-01 | Codebase architecture audit | Architect | Owner | review | Completed 2026-12-05; findings in ARCHITECTURE.md §6-7 |
| D-02 | Write ARCHITECTURE.md | Architect | Owner | review | Completed 2026-12-05; system diagram, module graph, data flow, tech debt |
| D-03 | Dependency vulnerability scan | Architect | Owner | review | Completed 2026-12-05; 2 critical (TD-01, TD-02), 4 medium, 4 minor in ARCHITECTURE.md |
| D-04 | Free-tier cloud research | Cloud SRE | Owner | backlog | DB, compute, auth — no credit card |
| D-05 | Write INFRA_PLAN.md | Cloud SRE | Owner | backlog | Chosen providers, reasoning, estimated limits |
| D-06 | Firebase prod config audit | Cloud SRE | Owner | backlog | SHA-1, auth providers, security rules |

## Pre-Discovery Work (done before governance)

| ID | Ticket | Agent | Validator | Status | Notes |
|----|--------|-------|-----------|--------|-------|
| P-01 | Backend health endpoint | Backend | Architect | done | needs validation |
| P-02 | Docker hardening | Backend | Cloud SRE | done | needs validation |
| P-03 | Privacy policy draft | Release | Architect | done | needs validation |
| P-04 | Medical disclaimer draft | Release | Architect | done | needs validation |

## Build Sprint Tickets (populated after discovery)
_Architect and SRE will produce BACKLOG.md with justified tickets. Owner approves before build starts._

| ID | Ticket | Agent | Validator | Status | Notes |
|----|--------|-------|-----------|--------|-------|
| | _awaiting discovery_ | | | | |

## Iteration Log
| # | Ticket | Agent | Validator | Result | Tokens | Duration | Notes |
|---|--------|-------|-----------|--------|--------|----------|-------|
| | | | | | | | |
