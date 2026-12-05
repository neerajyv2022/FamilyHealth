# Agent Communications Protocol

## Log Location
All agent communication is logged in `comms-log/` at the repo root.

## File Naming
One file per day: `comms-log/YYYY-MM-DD.md`

## CRITICAL: Branch Conflict Prevention
Each agent works on its own branch. To avoid comms-log merge conflicts:

1. **Before writing:** Pull latest from the base branch into your comms-log file:
   ```
   git fetch origin
   git checkout origin/claude/tech-stack-design-plan-h0echv -- comms-log/
   ```
2. **Append** your entry to the END of the file. NEVER rewrite or replace existing entries.
3. **Commit** the comms-log change immediately after writing.
4. The comms-log is append-only. If you see entries from other agents, KEEP them.

## Log Entry Format
Every message MUST use a REAL timestamp from the system clock.
Do NOT write `[Start]`, `[Done]`, or any placeholder. Get the actual time:
```
date +%H:%M    (Linux/Mac)
Get-Date -Format "HH:mm"    (PowerShell)
```

Format:
```markdown
### [HH:MM] FROM → TO
**Agent:** <agent-name> (<agent-type>/<model>)
**To:** <recipient-agent-name> | ALL | OWNER
**Type:** status | question | blocker | done | review-request
**Re:** <ticket ID from DELIVERY_PHASES.md>

<message body — keep SHORT>

---
```

## Example Log Entry

```markdown
### [14:32] UI/UX Engineer → Chief of Staff
**Agent:** UI/UX Engineer (claude/opus-4-6)
**To:** Chief of Staff
**Type:** done
**Re:** D-01 — Codebase architecture audit

Completed audit. ARCHITECTURE.md written with system diagram, module graph, 
tech debt register. 2 critical issues found (SQL injection, broken TypeORM version).
Committed as abc1234.

---
```

## Rules
1. EVERY agent-to-agent message gets logged — no exceptions
2. Agents MUST read today's log file before starting work to get context
3. ALWAYS use real HH:MM timestamps — never placeholders
4. ALWAYS pull latest comms-log before appending — never overwrite other entries
5. Keep messages SHORT — what you did, what changed, what's blocked
6. Always reference a ticket ID from DELIVERY_PHASES.md
7. The comms-log is a permanent historical record — never delete entries

## Message Types
| Type | When to Use |
|------|------------|
| `status` | Progress update, not blocking anything |
| `question` | Need an answer before continuing |
| `blocker` | Cannot continue, need help |
| `done` | Deliverable completed |
| `review-request` | Asking another agent or Owner to review work |
