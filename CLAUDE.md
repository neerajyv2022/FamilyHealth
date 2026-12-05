# FamilyHealth — Agent Instructions

## MANDATORY: Read Before ANY Work
Read these files in this exact order before doing anything:
1. **CONSTITUTION.md** — supreme rules, cannot be overridden
2. **COMMS_PROTOCOL.md** — how to communicate and log messages
3. **comms-log/<today's date>.md** — read today's log for context on what other agents have done
4. **DELIVERY_PHASES.md** — the current sprint, YOUR assigned tickets, and ticket states
5. **HEALTH_UI_GUIDELINES.md** — (UI/UX agent only) clinical design reference
6. **CHIEF_OF_STAFF.md** — (Chief of Staff only) full operating manual, current state, lessons learned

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
After reading the above, log your start in today's comms-log file:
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
