# Git hooks (GOV-02)

| Hook | Blocks | Bypass |
|------|--------|--------|
| `reference-transaction` | Any move of base (`claude/tech-stack-design-plan-h0echv`) unless the new SHA equals the `staging` tip AND `<git-common-dir>/fh-gate/<sha>` exists (written by `infra/integration-test.ps1`). Also blocks deleting base. Covers commit, merge, reset, pull, rebase and update-ref. `--no-verify` does not skip it. | `FH_OWNER=1` (Owner only) |
| `pre-commit` / `pre-merge-commit` | Commits on base. Staged line deletions under `comms-log/`. Changes to `CONSTITUTION.md`. Changes to `DELIVERY_PHASES.md` except in plain commits on `staging`; a merge into staging may never change it, and a merge elsewhere may only set it to base's copy (GOV-05). | `FH_OWNER=1` for base and Constitution. `--no-verify` is banned for agents. |

## Install (Owner, once)
After this directory is on base, run from any worktree:
```powershell
git config core.hooksPath C:/Users/neera/AndroidStudioProjects/FamilyHealth/infra/git-hooks
git config merge.ours.driver true   # GOV-05: .gitattributes DELIVERY_PHASES.md merge=ours
```
`core.hooksPath` is stored in the shared `.git/config`, so it applies to every worktree. The path points at the base checkout, so hook changes take effect only after they reach base. No hooks existed in `.git/hooks` before this (checked 2026-12-07).

## Bootstrap (CoS, once, before the first gated merge)
`staging` (4644283) is behind base (6043cf7) because f2d0776 and 6043cf7 were committed straight to base. Fast-forward staging first: `git -C <staging worktree> merge --ff-only claude/tech-stack-design-plan-h0echv`. Staging itself is not guarded.

## Gated base merge (CoS)
1. Merge the validated agent branch into `staging`.
2. In the staging worktree: `powershell -ExecutionPolicy Bypass -File infra/integration-test.ps1`
3. In the base worktree: `git merge --ff-only staging`. The hook refuses anything else. A fast-forward that changes only `*.md` files (board, comms, docs) needs no new marker, because the code is unchanged.
4. `git push origin claude/tech-stack-design-plan-h0echv staging` (GOV-08).

## Limits
- The marker is a plain file. The hook guards against mistakes and shortcuts, not against an agent that forges a marker. Forging one is a Constitution violation.
- Hooks run in Git for Windows' `sh`. `.gitattributes` forces LF on this directory, because CRLF breaks `sh`.
