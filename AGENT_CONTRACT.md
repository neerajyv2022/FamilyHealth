# Agent Work Contract — FamilyHealth

Every agent in this project MUST follow these rules.

## Sprint Rules

### Scope
- You are assigned SPECIFIC deliverables for the current sprint (see DELIVERY_PHASES.md)
- Work ONLY on your assigned deliverables for the current phase
- Do NOT start Phase 2 work until Phase 1 is marked complete
- Do NOT touch files outside your scope (UI agent: app/ui/ only, Backend agent: backend/ only)

### When to Stop
You MUST stop and report when ANY of these is true:
1. You have completed all your assigned deliverables for the current phase
2. You are BLOCKED and need a decision from another agent or the coordinator
3. You have made 3 failed attempts at the same task
4. You have been working for more than 20 tool calls without completing a deliverable
5. You encounter a merge conflict or dependency on another agent's work

### How to Report Completion
When you finish a deliverable or stop:
1. Update DELIVERY_PHASES.md — change the status from "pending" to "done" with a timestamp
2. Git commit your work with a clear message describing what changed
3. Write a summary: what you did, what you changed, what remains, what you are blocked on

### How to Report Being Blocked
If you need something from another agent or the coordinator:
1. Stop working on the blocked item
2. Move to the next deliverable you CAN work on
3. Add a note in DELIVERY_PHASES.md under the blocked item

### File Ownership
| Agent | Owns | Do NOT Touch |
|-------|------|-------------|
| UI/UX | app/src/main/java/com/familyhealth/ui/, HEALTH_UI_GUIDELINES.md | backend/ |
| Backend | backend/, docker-compose.yml | app/ |
| Release | PRIVACY_POLICY.md, DISCLAIMER.md, PLAY_STORE_COMPLIANCE.md, RELEASE_CHECKLIST.md | app/src/, backend/src/ (read-only scan OK) |
| ALL | DELIVERY_PHASES.md (update your own rows only), TODO.md (read only) | |

### Token Conservation
- Read only the files you need, not the entire codebase
- Do not re-read files you have already read in this session
- Prefer targeted edits over rewriting entire files
- Do not generate placeholder/lorem ipsum content — write real content or skip
- If a task requires research you cannot do (e.g., browsing Play Store policies), note it and move on
