<#
.SYNOPSIS
  GOV-03: the ONLY sanctioned way to deploy the FamilyHealth API to Railway.

.DESCRIPTION
  Refuses to deploy unless every gate passes:
    1. Working tree is clean (git status --porcelain is empty).
    2. HEAD equals the base tip (refs/heads/claude/tech-stack-design-plan-h0echv).
    3. A GOV-01 pass marker exists for HEAD: <git-common-dir>/fh-gate/<sha>.
    4. FIX-01 preflight: e60bc47 is an ancestor, database.config.ts loads dist/migrations,
       and the Dockerfile CMD runs migration:run.
  Then it runs `railway up` from THIS checkout (not the AndroidStudioProjects folder),
  waits for GET /health 200, and records deployed_sha in .railway/MANIFEST.yml.

  /health does not prove the DB works (app.controller.ts returns a constant), so the
  script also needs a post-deploy migration count. The Railway DB access path is not
  confirmed yet (FIX-01 step 4b, Cloud SRE). Until it is, pass -VerifyCommand. Without
  it the deploy is recorded as `verified: false` and the script exits 2.
  Law 7: this script does not guess the access path.

.PARAMETER VerifyCommand
  Script block that prints the typeorm_migrations row count from the PRODUCTION DB.
  Cloud SRE sets the confirmed form after FIX-01, e.g.
    -VerifyCommand { <confirmed railway command that runs:> select count(*) from typeorm_migrations }

.EXAMPLE
  # from a clean checkout of base, after infra/integration-test.ps1 passed on that commit
  git checkout --detach claude/tech-stack-design-plan-h0echv
  powershell -ExecutionPolicy Bypass -File deploy/railway-deploy.ps1 -VerifyCommand { ... }
#>
[CmdletBinding()]
param(
  [scriptblock]$VerifyCommand,
  [string]$BaseRef = 'refs/heads/claude/tech-stack-design-plan-h0echv',
  [string]$ApiUrl = 'https://api-production-0a72710e.up.railway.app',
  [int]$HealthTimeoutSec = 600
)

# See infra/integration-test.ps1 for why this is 'Continue'. Failures go through Stop-Deploy.
$ErrorActionPreference = 'Continue'
$Repo = (git rev-parse --show-toplevel).Trim()
Set-Location $Repo

function Write-Step($msg) { Write-Host "[GOV-03] $msg" -ForegroundColor Cyan }
function Stop-Deploy($msg) { Write-Host "[GOV-03] REFUSED: $msg" -ForegroundColor Red; exit 1 }

# ---- Gates ---------------------------------------------------------------
if (git status --porcelain) { Stop-Deploy 'working tree is not clean' }
$Sha = (git rev-parse HEAD).Trim()
$BaseSha = (git rev-parse $BaseRef).Trim()
if ($Sha -ne $BaseSha) { Stop-Deploy "HEAD $Sha is not the base tip $BaseSha" }

$CommonDir = (git rev-parse --git-common-dir).Trim()
if (-not [IO.Path]::IsPathRooted($CommonDir)) { $CommonDir = Join-Path $Repo $CommonDir }
$Marker = Join-Path $CommonDir "fh-gate/$Sha"
if (-not (Test-Path $Marker)) { Stop-Deploy "no GOV-01 pass marker for $Sha. Run infra/integration-test.ps1 on this commit first." }

git merge-base --is-ancestor e60bc47 HEAD
if ($LASTEXITCODE -ne 0) { Stop-Deploy 'e60bc47 (SRE-01 migration fix) is not in HEAD' }
if (-not (Select-String -Quiet -SimpleMatch 'dist/migrations' backend/src/config/database.config.ts)) { Stop-Deploy 'database.config.ts does not load dist/migrations' }
if (-not (Select-String -Quiet -SimpleMatch 'migration:run' backend/Dockerfile)) { Stop-Deploy 'backend/Dockerfile CMD does not run migration:run' }
if (-not (Get-Command railway -ErrorAction SilentlyContinue)) { Stop-Deploy 'railway CLI not found on PATH' }
# The Railway CLI links projects per directory. A new worktree may not be linked yet.
railway status *> $null
if ($LASTEXITCODE -ne 0) { Stop-Deploy 'railway is not linked in this checkout. Run `railway link` here (project familyhealth) and retry.' }

$Expected = @(Get-ChildItem backend/src/migrations -Filter '*.ts').Count
Write-Step "All gates passed for $Sha. Expecting $Expected migrations in prod."

# ---- Deploy --------------------------------------------------------------
Write-Step 'railway up ./backend --path-as-root --service api --detach'
railway up ./backend --path-as-root --service api --detach
if ($LASTEXITCODE -ne 0) { Write-Host '[GOV-03] FAIL: railway up failed' -ForegroundColor Red; exit 1 }

# The old container keeps answering /health during the build, so a 200 here only means
# "the service is up". The migration count below is the real evidence.
Write-Step "Waiting for $ApiUrl/health"
$deadline = (Get-Date).AddSeconds($HealthTimeoutSec)
$healthy = $false
while ((Get-Date) -lt $deadline) {
  try { if ((Invoke-WebRequest -UseBasicParsing -TimeoutSec 15 "$ApiUrl/health").StatusCode -eq 200) { $healthy = $true; break } } catch {}
  Start-Sleep -Seconds 10
}
if (-not $healthy) { Write-Host '[GOV-03] FAIL: /health never returned 200' -ForegroundColor Red; exit 1 }

# ---- Verify migrations ---------------------------------------------------
$verified = 'false'
$evidence = 'no VerifyCommand supplied; DB access path pending FIX-01 step 4b'
if ($VerifyCommand) {
  $count = ((& $VerifyCommand) | Out-String).Trim()
  if ($count -notmatch "(^|\s)$Expected(\s|$)") {
    Write-Host "[GOV-03] FAIL: prod typeorm_migrations returned '$count', expected $Expected. Raise a P0 for Backend Engineer." -ForegroundColor Red
    exit 1
  }
  $verified = 'true'
  $evidence = "typeorm_migrations = $Expected"
}

# ---- Record --------------------------------------------------------------
$manifest = '.railway/MANIFEST.yml'
$stamp = Get-Date -Format o
$block = "deployed_sha: $Sha`r`ndeployed_at: $stamp`r`ndeployed_by: deploy/railway-deploy.ps1`r`nverified: $verified   # $evidence"
$text = Get-Content -Raw $manifest
if ($text -match '(?m)^deployed_sha:') {
  $text = [regex]::Replace($text, '(?ms)^deployed_sha:.*?^verified:[^\r\n]*', $block)
} else {
  $text = $text.TrimEnd() + "`r`n`r`n# Written by deploy/railway-deploy.ps1. Do not edit by hand.`r`n" + $block + "`r`n"
}
Set-Content -Encoding utf8 -NoNewline $manifest $text
Write-Host "[GOV-03] Deployed $Sha. MANIFEST.yml updated (verified: $verified)." -ForegroundColor Green
Write-Host '[GOV-03] HEAD is the base tip, so commit MANIFEST.yml on your agent branch: copy the file there, commit, and send it through staging.'
if ($verified -ne 'true') { exit 2 }
