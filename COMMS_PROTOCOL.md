# Agent Communications Protocol

## Log Location
All agent communication is logged in `comms-log/` at the repo root.

## File Naming
One file per day: `comms-log/YYYY-MM-DD.md`

Example: `comms-log/2026-12-05.md`

## Log Entry Format
Every message between agents MUST be appended to today's log file in this exact format:

```markdown
### [HH:MM] FROM → TO
**Agent:** <agent-name> (<agent-type>/<model>)
**To:** <recipient-agent-name> | ALL | OWNER
**Type:** status | question | blocker | done | review-request
**Re:** <deliverable ID from DELIVERY_PHASES.md, e.g. "1.1">

<message body>

---
```

## Example Log Entry

```markdown
### [14:32] UI/UX Engineer → Chief of Staff
**Agent:** UI/UX Engineer (claude/opus-4-6)
**To:** Chief of Staff
**Type:** done
**Re:** 1.1 — Dashboard screen polished

Completed Dashboard polish. Changes:
- Added hero card with latest BP reading
- Color-coded readings per ClinicalColors
- Added 7-day sparkline
Committed as abc1234.

---
```

## Rules
1. EVERY agent-to-agent message gets logged — no exceptions
2. Agents MUST read today's log file before starting work to get context
3. When sending via `orca orchestration send`, ALSO append to the log file
4. The Chief of Staff reads the log to track progress
5. The Owner reads the log to understand what happened
6. Keep messages SHORT — what you did, what changed, what's blocked
7. Always reference a deliverable ID from DELIVERY_PHASES.md

## Message Types
| Type | When to Use |
|------|------------|
| `status` | Progress update, not blocking anything |
| `question` | Need an answer before continuing |
| `blocker` | Cannot continue, need help |
| `done` | Deliverable completed |
| `review-request` | Asking another agent or Owner to review work |
