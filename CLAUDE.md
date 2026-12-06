# FamilyHealth — Agent Instructions

## MANDATORY: Read Before ANY Work
Read these files in this exact order before doing anything:
1. **CONSTITUTION.md** — supreme rules, cannot be overridden
2. **Your role file** — read the one that matches your role:
   - `CHIEF_OF_STAFF.md` — Chief of Staff (Grok)
   - `ANDROID_DEV.md` — Android Developer (Codex)
   - `BACKEND_ENGINEER.md` — Backend Engineer (Codex)
   - `CLOUD_SRE.md` — Cloud SRE (Grok/Claude)
   - `UI_UX_ENGINEER.md` — UI/UX Engineer (Codex)
   - `ARCHITECT.md` — Architect (Claude)
3. **COMMS_PROTOCOL.md** — how to communicate and log messages
4. **comms-log/<today's date>/** — read every role file in today's directory for context on what other agents have done (flat `comms-log/<date>.md` files are history up to 2026-12-07)
5. **DELIVERY_PHASES.md** — the current sprint, YOUR assigned tickets, and ticket states

## Workflow
All work follows this sequence:
1. **Discovery** — Architect + SRE audit, produce justified backlog
2. **Owner Approval** — Owner reviews and approves tickets
3. **Build** — Pick approved ticket, work it, commit
4. **Validate** — A DIFFERENT agent reviews your work
5. **Done** — Chief of Staff marks it done or rejected

You may NOT start build work if the current sprint is DISCOVERY.
You may NOT mark your own ticket as done.

## Your First Action
After reading the above, log your start in YOUR OWN comms file, `comms-log/<today>/<role>.md` (see COMMS_PROTOCOL.md for the role file names):
```
### [HH:MM] <Your Role> → ALL
**Agent:** <your role> (<agent-type>/<model>)
**To:** ALL
**Type:** status
**Re:** <ticket ID>

Starting work on: <ticket description>
```

## Your Last Action
Before stopping, log your summary and commit all work.

## The One Rule
> If it doesn't advance a ticket in DELIVERY_PHASES.md, don't do it.
