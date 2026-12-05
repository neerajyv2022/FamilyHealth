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
1. Update DELIVERY_PHASES.md — change the status to "review" (NOT "done" — only Chief of Staff marks done after integration test)
2. Git commit your work with a clear message describing what changed
3. Write a summary: what you did, what you changed, what remains, what you are blocked on

### Integration Test Requirement
If you are assigned as the integration tester for a sprint (SRE or Backend), you MUST:
1. Merge all validated branches to the staging branch
2. Run: `docker-compose down; docker-compose up -d --build`
3. Wait for NestJS to log "Nest application successfully started"
4. Verify: `GET /` returns 200
5. Run: `npm run migration:run` (if DB changes)
6. Report PASS or FAIL with evidence (logs, error messages)
If ANY check fails, file a P0 bug ticket and BLOCK the merge to base.

### How to Report Being Blocked
If you need something from another agent or the coordinator:
1. Stop working on the blocked item
2. Move to the next deliverable you CAN work on
3. Add a note in DELIVERY_PHASES.md under the blocked item

### File Ownership
| Agent | Owns | Do NOT Touch |
|-------|------|-------------|
| UI/UX | app/src/.../ui/, HEALTH_UI_GUIDELINES.md | backend/ |
| Android Dev | app/src/ (data/, sync/, di/, remote/, workers/) | backend/ |
| Backend | backend/src/, docker-compose.yml | app/ |
| Cloud SRE | infra/, deploy/, docker-compose*.yml, .env.* | app/src/, backend/src/ |
| Architect | ARCHITECTURE.md, build.gradle*, settings.gradle* | No bulk code edits |
| Release | PRIVACY_POLICY.md, DISCLAIMER.md, PLAY_STORE_COMPLIANCE.md | app/src/, backend/src/ |
| Chief of Staff | DELIVERY_PHASES.md, comms-log/ | app/src/, backend/src/ |
| ALL | DELIVERY_PHASES.md (update your own rows only), TODO.md (read only) | |

### Token Conservation
- Read only the files you need, not the entire codebase
- Do not re-read files you have already read in this session
- Prefer targeted edits over rewriting entire files
- Do not generate placeholder/lorem ipsum content — write real content or skip
- If a task requires research you cannot do (e.g., browsing Play Store policies), note it and move on
