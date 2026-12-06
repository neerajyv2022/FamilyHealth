# Agent Communications Protocol

## Log Location
All agent communication is logged in `comms-log/` at the repo root.

## File Naming: One Writer Per File (GOV-04, from 2026-12-08)
Each agent writes ONLY its own file:

```
comms-log/YYYY-MM-DD/<role>.md
```

| Role | File |
|------|------|
| Chief of Staff | `chief-of-staff.md` |
| Architect | `architect.md` |
| Cloud SRE | `cloud-sre.md` |
| Backend Engineer | `backend-engineer.md` |
| Android Developer | `android-dev.md` |
| UI/UX Engineer | `ui-ux-engineer.md` |
| Release Manager | `release-manager.md` |
| Process Improvement Manager | `process-improvement.md` |
| RCA | `rca.md` |
| Owner / Coordinator | `owner.md` |

Every file has exactly one writer, so two branches never edit the same file and a merge cannot drop entries.
Flat files up to `comms-log/2026-12-07.md` are history. Do not write new entries to them.

## Branch Rules
1. **Never** copy comms-log from another ref (`git checkout <ref> -- comms-log/`). That command overwrote newer entries with stale ones and caused the 2026-12-06 losses.
2. **Append** to the END of your own file. Never edit or remove a line, yours or anyone's. To correct something, append a new entry. The `pre-commit` hook (GOV-02) refuses any staged line deletion under `comms-log/`.
3. **Commit** your comms file on your own branch right after writing.
4. **Reading** other agents' entries: read them without copying, e.g. `git show <base>:comms-log/<date>/<role>.md` or `git log -p <branch> -- comms-log/`.
5. `.gitattributes` sets `comms-log/** merge=union`, so even the old shared flat files merge without losing lines.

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
2. Agents MUST read every file in today's `comms-log/YYYY-MM-DD/` directory on base before starting work
3. ALWAYS use real HH:MM timestamps — never placeholders
4. Write ONLY your own role file. Never copy, overwrite or edit another agent's entries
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
