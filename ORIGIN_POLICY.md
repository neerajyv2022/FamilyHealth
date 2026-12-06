# What GitHub (`origin`) Is For — GOV-08

**Decided:** Owner, 2026-12-07 (GOV-08 approved). Drafted by Process Improvement Manager.

## Problem
`origin` (https://github.com/neerajyv2022/FamilyHealth.git) was 7 commits behind local base on 2026-12-07 and had no `staging` branch. Agents followed COMMS_PROTOCOL step 1 (`git checkout origin/<base> -- comms-log/`) and overwrote newer local entries with stale copies. On 2026-12-06 origin had 61 lines of comms-log and base had 97. Nobody had defined what origin was for, so it drifted.

## Decision
1. **Local base is the source of truth.** The base worktree is `C:\Users\neera\AndroidStudioProjects\FamilyHealth`, branch `claude/tech-stack-design-plan-h0echv`. Agents read other branches' work through local refs. They never copy files from `origin/*` (that step was removed from COMMS_PROTOCOL.md in GOV-04).
2. **origin is a mirror of base and staging.** It serves as the off-machine backup, and after Dec 13 as the source for CI and GitHub-sourced Railway deploys.
3. **The mirror is kept exact.** Every time the Chief of Staff fast-forwards base to staging, CoS pushes both branches in the same step:
   ```powershell
   git push origin claude/tech-stack-design-plan-h0echv staging
   ```
   Fast-forward only. Never `--force`. If the push is rejected, origin has commits that base lacks. Stop and report to the Owner. Do not overwrite them.
4. **Agent branches are not pushed** unless the Owner asks. They stay local.
5. **Drift check** (CoS startup checklist): `git fetch origin` then `git rev-list --count origin/claude/tech-stack-design-plan-h0echv..claude/tech-stack-design-plan-h0echv` must print `0`. If it does not, push as in step 3.

## One-time sync (Owner or CoS)
On 2026-12-07, `origin/claude/tech-stack-design-plan-h0echv` is an ancestor of base, so a plain fast-forward push works. Run it once after this GOV batch is on base:
```powershell
git push origin claude/tech-stack-design-plan-h0echv staging
```
The repo's visibility on GitHub was not checked here. If it is public, the Owner should confirm that pushing is acceptable. Base holds no secrets (Railway and Firebase secrets live in the Railway dashboard and `backend/.env`, which is gitignored), but it does contain the Railway project ID and public API URL.

## After Dec 13 (not in this ticket)
- GitHub branch protection on base, plus a CI job that runs GOV-01 on PRs.
- Railway deploys sourced from GitHub and pinned to base, which retires local `railway up` and the GOV-03 script.
