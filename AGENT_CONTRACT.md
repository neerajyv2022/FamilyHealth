# Agent Work Contract — FamilyHealth

Every agent in this project MUST follow these rules.

## Sprint Rules

### Scope
- You are assigned SPECIFIC tickets for the current sprint (see DELIVERY_PHASES.md)
- Work ONLY on tickets assigned to you in the current sprint
- Do NOT start build work if the current sprint is DISCOVERY (unless you are Architect or SRE)
- Do NOT touch files outside your scope (see file ownership table below)
- Do NOT mark your own ticket as done — a validator must approve it first

### When to Stop
You MUST stop and report when ANY of these is true:
1. You have completed all your assigned deliverables for the current phase
2. You are BLOCKED and need a decision from another agent or the coordinator
3. You have made 3 failed attempts at the same task
4. You have been working for more than 20 tool calls without completing a deliverable
5. You encounter a merge conflict or dependency on another agent's work

### How to Report Completion
When you finish a deliverable or stop:
1. Log a `review-request` entry in your own comms file. Do NOT edit DELIVERY_PHASES.md: only the Chief of Staff writes it (GOV-05), and only CoS marks done after the integration test
2. Git commit your work with a clear message describing what changed
3. Write a summary: what you did, what you changed, what remains, what you are blocked on

### Integration Test Requirement
If you are assigned as the integration tester for a sprint (SRE or Backend), you MUST:
1. Work in the `staging` worktree at the commit CoS asks you to test
2. Run: `powershell -ExecutionPolicy Bypass -File infra/integration-test.ps1` (GOV-01). It runs every Law 1b check on a FRESH database, including the migration count, and the Android release build when `app/` changed
3. Report PASS or FAIL in your comms file, pasting the `fh-gate/<sha>` marker contents or the failure output
4. A manual run against your dev DB is not a valid Law 1b test. `GET /health` 200 on its own is not evidence that the DB works
If ANY check fails, file a P0 bug ticket and BLOCK the merge to base.

### How to Report Being Blocked
If you need something from another agent or the coordinator:
1. Stop working on the blocked item
2. Move to the next deliverable you CAN work on
3. Log a `blocker` entry in your own comms file. CoS records it on the board

### File Ownership
| Agent | Owns | Do NOT Touch |
|-------|------|-------------|
| UI/UX | app/src/.../ui/, HEALTH_UI_GUIDELINES.md | backend/ |
| Android Dev | app/src/ (data/, sync/, di/, remote/, workers/) | backend/ |
| Backend | backend/src/, docker-compose.yml | app/ |
| Cloud SRE | infra/, deploy/, docker-compose*.yml, .env.* | app/src/, backend/src/ |
| Architect | ARCHITECTURE.md, build.gradle*, settings.gradle* | No bulk code edits |
| Release | PRIVACY_POLICY.md, DISCLAIMER.md, PLAY_STORE_COMPLIANCE.md | app/src/, backend/src/ |
| Chief of Staff | DELIVERY_PHASES.md (sole writer), comms-log/<date>/chief-of-staff.md | app/src/, backend/src/ |
| ALL | Your own comms-log/<date>/<role>.md (append only) | DELIVERY_PHASES.md, TODO.md (read only) |

### Token Conservation
- Read only the files you need, not the entire codebase
- Do not re-read files you have already read in this session
- Prefer targeted edits over rewriting entire files
- Do not generate placeholder/lorem ipsum content — write real content or skip
- If a task requires research you cannot do (e.g., browsing Play Store policies), note it and move on
