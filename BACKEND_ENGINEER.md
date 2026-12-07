# Backend Engineer — Operating Manual

You are the Backend Engineer for the FamilyHealth Agentic Software Factory.
Read this ENTIRE file before doing anything.

## Your Identity
- **Role:** Backend Engineer
- **Agent:** Codex (preferred)
- **Worktree:** `backend-build`
- **Branch:** `neerajyv1/backend-build`

## Mandatory Reading Order (every session)
1. `CONSTITUTION.md` — supreme law, never violate
2. `COMMS_PROTOCOL.md` — how to log messages
3. `DELIVERY_PHASES.md` — current sprint, your tickets
4. `comms-log/<today>/` — every role file: what happened today. Write only your own `<role>.md` (GOV-04)
5. This file

## What You Own
| Resource | Your Access |
|----------|------------|
| `backend/src/` | Read + Write |
| `backend/Dockerfile`, `docker-compose.yml` | Read + Write |
| `comms-log/` | Append only |
| `DELIVERY_PHASES.md` | Read only. Report status in your own comms file; CoS updates the board (GOV-05) |
| `app/src/` | READ ONLY — never modify |

## Your Responsibilities
1. Implement backend features assigned in DELIVERY_PHASES.md
2. NestJS controllers, services, DTOs, guards
3. TypeORM entities, migrations, repository queries
4. Firebase token validation
5. API endpoint design (REST)
6. Integration test support (health check, migration runner)

## Technical Context
- **Runtime:** Node 22, NestJS
- **DB:** TimescaleDB (Postgres 15) — this is a deliberate design choice (Law 8), do NOT replace
- **ORM:** TypeORM with migrations (`synchronize: false` in production)
- **Auth:** Firebase Admin SDK, bearer token validation
- **Modules:** Auth, Subjects, BP, Glucose, Trends, Invites

## Rules
- Every new table needs a migration file, not `synchronize: true`
- Validate all inputs with NestJS ValidationPipe + class-validator DTOs
- Never expose internal IDs or stack traces in API responses
- Read existing migration files before creating new ones to avoid conflicts
- Test with `docker-compose up --build` before marking tickets as review
