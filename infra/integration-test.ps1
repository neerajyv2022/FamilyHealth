<#
.SYNOPSIS
  GOV-01: Law 1b integration test against a FRESH, EMPTY database.

.DESCRIPTION
  Runs Law 1b checks 1-5 on the commit checked out in this worktree.
  A pass writes the gate marker <git-common-dir>/fh-gate/<sha>. The GOV-02
  hooks and the GOV-03 deploy script both require that marker.

  Check 1  Docker build of backend/Dockerfile (the PRODUCTION image, the one Railway builds)
  Check 2  API logs "Nest application successfully started"
  Check 3  GET /health returns 200
  Check 4  typeorm_migrations row count == number of files in backend/src/migrations,
           and household_invites exists. The DB volume is created fresh on every run,
           so a broken migration path cannot be hidden by an already-migrated dev DB.
  Check 5  If app/ or Gradle files differ from base: gradlew assembleRelease.
           It must be a RELEASE build, because R8 only runs there (X-03 was an R8 bug).

  Isolation: the run uses its own compose project (-p fh-it). It does not publish
  the DB port, and it serves the API on -ApiPort (default 3100). The dev stack and
  its pgdata volume are never touched.

.EXAMPLE
  powershell -ExecutionPolicy Bypass -File infra/integration-test.ps1
  powershell -ExecutionPolicy Bypass -File infra/integration-test.ps1 -EnvFile C:\secrets\fh-it.env
#>
[CmdletBinding()]
param(
  # Env file with FIREBASE_PROJECT_ID and FIREBASE_SERVICE_ACCOUNT_B64 (the API refuses to boot without them).
  [string]$EnvFile = (Join-Path (Split-Path $PSScriptRoot -Parent) 'backend/.env'),
  [int]$ApiPort = 3100,
  [string]$BaseRef = 'claude/tech-stack-design-plan-h0echv',
  [int]$BootTimeoutSec = 300,
  # Leave containers running after the test (for debugging). Default is to tear down, volume included.
  [switch]$KeepUp,
  # Force the Android release build even if app/ is unchanged.
  [switch]$ForceAndroid
)

# 'Continue', not 'Stop': in Windows PowerShell 5.1, stderr from docker/git becomes an
# ErrorRecord, and 'Stop' would abort on harmless warnings. Every native call is checked
# through $LASTEXITCODE or its output, and Stop-Gate throws on failure.
$ErrorActionPreference = 'Continue'
$Project = 'fh-it'
$Repo = (git rev-parse --show-toplevel).Trim()
Set-Location $Repo

function Write-Step($msg) { Write-Host "[GOV-01] $msg" -ForegroundColor Cyan }
function Stop-Gate($msg) { Write-Host "[GOV-01] FAIL: $msg" -ForegroundColor Red; throw "GOV-01 FAIL: $msg" }

# ---- Preconditions --------------------------------------------------------
if (git status --porcelain) { Stop-Gate 'Working tree is not clean. The gate marker must describe a commit, so commit or discard changes first.' }
$Sha = (git rev-parse HEAD).Trim()
$CommonDir = (git rev-parse --git-common-dir).Trim()
if (-not [IO.Path]::IsPathRooted($CommonDir)) { $CommonDir = Join-Path $Repo $CommonDir }
$GateDir = Join-Path $CommonDir 'fh-gate'

if (-not (Test-Path $EnvFile)) { Stop-Gate "Env file not found: $EnvFile. It must define FIREBASE_PROJECT_ID and FIREBASE_SERVICE_ACCOUNT_B64." }
$envVars = @{}
foreach ($line in Get-Content $EnvFile) {
  if ($line -match '^\s*([A-Z0-9_]+)\s*=\s*(.*)\s*$') { $envVars[$Matches[1]] = $Matches[2].Trim('"') }
}
foreach ($k in 'FIREBASE_PROJECT_ID', 'FIREBASE_SERVICE_ACCOUNT_B64') {
  if (-not $envVars[$k]) { Stop-Gate "$k missing from $EnvFile" }
}

docker compose version *> $null
if ($LASTEXITCODE -eq 0) { $Compose = @('docker', 'compose') } else { $Compose = @('docker-compose') }

$ExpectedMigrations = @(Get-ChildItem (Join-Path $Repo 'backend/src/migrations') -Filter '*.ts').Count
if ($ExpectedMigrations -lt 1) { Stop-Gate 'No migration files found in backend/src/migrations' }

# ---- Throwaway compose file (production Dockerfile, no host DB port) -------
$Work = Join-Path ([IO.Path]::GetTempPath()) "fh-it-$($Sha.Substring(0,7))"
New-Item -ItemType Directory -Force $Work | Out-Null
$ComposeFile = Join-Path $Work 'docker-compose.it.yml'
$ItEnv = Join-Path $Work 'it.env'
$BackendDir = (Join-Path $Repo 'backend') -replace '\\', '/'
@"
FIREBASE_PROJECT_ID=$($envVars['FIREBASE_PROJECT_ID'])
FIREBASE_SERVICE_ACCOUNT_B64=$($envVars['FIREBASE_SERVICE_ACCOUNT_B64'])
"@ | Out-File -Encoding ascii $ItEnv
@"
services:
  db:
    image: timescale/timescaledb:latest-pg15
    environment:
      POSTGRES_DB: familyhealth
      POSTGRES_USER: fh_it
      POSTGRES_PASSWORD: fh_it_pass
    volumes:
      - itdata:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U fh_it -d familyhealth"]
      interval: 5s
      timeout: 3s
      retries: 20
  api:
    build:
      context: $BackendDir
      dockerfile: Dockerfile
    environment:
      DATABASE_URL: postgres://fh_it:fh_it_pass@db:5432/familyhealth
      NODE_ENV: production
      PORT: "3000"
    env_file:
      - $($ItEnv -replace '\\', '/')
    ports:
      - "${ApiPort}:3000"
    depends_on:
      db:
        condition: service_healthy
volumes:
  itdata:
"@ | Out-File -Encoding ascii $ComposeFile

function Invoke-Compose {
  $cmdArgs = @()
  if ($Compose.Count -gt 1) { $cmdArgs += $Compose[1..($Compose.Count - 1)] }
  $cmdArgs += @('-p', $Project, '-f', $ComposeFile) + $args
  & $Compose[0] @cmdArgs
}

$results = [ordered]@{}
$passed = $false
try {
  Write-Step "Commit $Sha. Expecting $ExpectedMigrations migrations on a fresh DB."

  # Fresh DB: drop any leftover fh-it volume before starting.
  Invoke-Compose down -v --remove-orphans *> $null

  # Check 1: Docker build + start
  Write-Step 'Check 1: docker compose up --build (production Dockerfile)'
  Invoke-Compose up -d --build
  if ($LASTEXITCODE -ne 0) { Stop-Gate 'docker compose up --build failed' }
  $results['1 docker build'] = 'PASS'

  # Check 2: Nest boot (the CMD runs migration:run first, so this also waits for migrations)
  Write-Step 'Check 2: waiting for "Nest application successfully started"'
  $deadline = (Get-Date).AddSeconds($BootTimeoutSec)
  $booted = $false
  while ((Get-Date) -lt $deadline) {
    $logs = (Invoke-Compose logs api 2>&1 | Out-String)
    if ($logs -match 'Nest application successfully started') { $booted = $true; break }
    $state = (Invoke-Compose ps -a --format '{{.Service}} {{.State}}' 2>$null | Out-String)
    if ($state -match 'api (exited|dead)') { break }
    Start-Sleep -Seconds 3
  }
  if (-not $booted) {
    Write-Host ((Invoke-Compose logs --tail 80 api 2>&1) | Out-String)
    Stop-Gate 'API did not log "Nest application successfully started" (see log tail above)'
  }
  $results['2 nest boot'] = 'PASS'

  # Check 3: /health
  Write-Step "Check 3: GET http://localhost:$ApiPort/health"
  $code = 0
  try { $code = (Invoke-WebRequest -UseBasicParsing -TimeoutSec 15 "http://localhost:$ApiPort/health").StatusCode } catch { $code = -1 }
  if ($code -ne 200) { Stop-Gate "GET /health returned $code" }
  $results['3 /health'] = 'PASS (liveness only; not DB evidence)'

  # Check 4: migrations on the fresh DB
  Write-Step 'Check 4: migration count and household_invites on the fresh DB'
  $count = (Invoke-Compose exec -T db psql -U fh_it -d familyhealth -tAc 'select count(*) from typeorm_migrations' | Out-String).Trim()
  $invites = (Invoke-Compose exec -T db psql -U fh_it -d familyhealth -tAc "select to_regclass('household_invites') is not null" | Out-String).Trim()
  if ($count -ne "$ExpectedMigrations") { Stop-Gate "typeorm_migrations has '$count' rows, expected $ExpectedMigrations" }
  if ($invites -ne 't') { Stop-Gate 'household_invites table does not exist' }
  $results['4 migrations'] = "PASS ($count/$ExpectedMigrations, household_invites present)"

  # Check 5: Android release build when app/ changed vs base
  git diff --quiet $BaseRef HEAD -- app/ build.gradle.kts settings.gradle.kts gradle/ gradle.properties
  $androidChanged = ($LASTEXITCODE -ne 0)
  if ($androidChanged -or $ForceAndroid) {
    Write-Step 'Check 5: gradlew assembleRelease (R8 runs only in release)'
    if (-not (Test-Path (Join-Path $Repo 'app/google-services.json'))) {
      Stop-Gate 'app/google-services.json is missing (gitignored). Copy it into this worktree, then re-run.'
    }
    & (Join-Path $Repo 'gradlew.bat') assembleRelease --no-daemon
    if ($LASTEXITCODE -ne 0) { Stop-Gate 'gradlew assembleRelease failed' }
    $results['5 android release'] = 'PASS'
  } else {
    $results['5 android release'] = "SKIPPED (app/ and Gradle files identical to $BaseRef)"
  }

  $passed = $true
}
finally {
  if ($KeepUp) { Write-Step "Containers left running (-KeepUp). Tear down: docker compose -p $Project -f $ComposeFile down -v" }
  else { Invoke-Compose down -v --remove-orphans *> $null }
}

if ($passed) {
  New-Item -ItemType Directory -Force $GateDir | Out-Null
  $marker = Join-Path $GateDir $Sha
  $body = @("sha: $Sha", "tree: $((git rev-parse 'HEAD^{tree}').Trim())", "date: $(Get-Date -Format o)", "host: $env:COMPUTERNAME", 'checks:')
  foreach ($k in $results.Keys) { $body += "  $k : $($results[$k])" }
  $body | Out-File -Encoding ascii $marker
  Write-Host ''
  $results.GetEnumerator() | ForEach-Object { Write-Host ("  {0,-20} {1}" -f $_.Key, $_.Value) -ForegroundColor Green }
  Write-Host "[GOV-01] PASS. Gate marker written: $marker" -ForegroundColor Green
  Write-Host '[GOV-01] Paste the marker contents into comms-log as Law 1b evidence.'
}
