# Railway setup — B-09 and B-10

Nothing in this file has been provisioned. This machine has no Railway CLI and no Railway login. The project, the volume, and both services are created when you run the steps below. Do not add a payment method.

Backend validates this ticket. Do not mark it done here.

## What you are creating

One Railway project, `familyhealth`, on the Free plan.

| Service | Source | Public |
|---------|--------|--------|
| `db` | Community image `timescale/timescaledb:latest-pg15`, pinned by digest in `.railway/railway.ts` | No. Private network only. |
| `api` | `backend/Dockerfile` in this repo, uploaded with `railway up` | `https://<api>.up.railway.app` only. |

The database volume is `db-data`, 500 MB, mounted at `/var/lib/postgresql/data`. Railway's Free and Trial cap is 0.5 GB, and the pricing table lists that cap as 500 MB. Do not resize it. Live resize is a paid feature.

Do not use **+ New → Database → PostgreSQL**. That template is stock Postgres (`ghcr.io/railwayapp-templates/postgres-ssl:18` in the Railway SDK). Migrations 004 and 005 need TimescaleDB Community.

`railway.toml` is not in this repo. Railway's config-as-code file is deprecated, and new services cannot opt into it. The project file is `.railway/railway.ts`. It is applied by the CLI, not read automatically on deploy.

## Spend rules

Read on 2026-12-05 from [Railway's Free plan page](https://docs.railway.com/pricing/free-plan) and [volume limits](https://docs.railway.com/reference/volumes).

- A new account starts on a 30-day Trial with a one-time $5 grant. No card.
- The Free plan page says Free is $0 with $5 of usage each month, no card. When the credit is spent, services stop and a Free-plan volume is kept.
- A Railway reply on Central Station (2026-11-27) said the Free credit after Trial is $1 a month. If the [Plans page](https://railway.com/workspace/plans) shows $1, believe the page. Still no card.
- Trial volumes are deleted 30 days after the trial credit expires unless the account has left the Trial. When the trial ends, switch to **Free** on the Plans page and redeploy. Do not choose Hobby. Hobby is $5 a month and requires a card.
- Take a `pg_dump` from a laptop before the trial end date. Free Railway has no backups. That dump is a later step, not part of the first login.
- Two services that stay awake can spend the monthly credit early and stop until the next cycle. An open database connection counts as outbound traffic, so the API pool can keep both services awake. That stop is the zero-spend behavior. Accepted for this pilot.

## 1. Install the CLI

Use Node 22. The API image is Node 22, and the Railway SDK requires Node 22 or newer.

```powershell
node -v
npm i -g @railway/cli
railway --version
```

The npm install is the Windows path from [the CLI docs](https://docs.railway.com/cli). `railway.com/install.sh` is for Bash.

## 2. Log in without a card

```powershell
cd C:\Users\neera\orca\workspaces\FamilyHealth\cloud-sre
railway login
```

A browser opens. Create the account or sign in. When Railway asks for a plan or a card, close that prompt. Do not start Hobby. Do not connect a billing account.

## 3. Install the IaC SDK and create the project

```powershell
npm install --prefix .railway
railway init --name familyhealth
```

`railway init` links this directory to the new project. Create one project only. Free allows one project. If the command asks for a workspace, pick your personal workspace.

## 4. Preview, then apply

```powershell
railway config plan
```

The plan must show:

- create service `db` from the pinned `timescale/timescaledb:latest-pg15` image
- create volume `db-data` at 500 MB, mounted on `db` at `/var/lib/postgresql/data`
- create service `api` with Dockerfile builder, health check `/`, and `DATABASE_URL` pointing at `${{db.RAILWAY_PRIVATE_DOMAIN}}`
- no database resource (no one-click Postgres)
- no TCP proxy
- no custom domain
- no change that adds a payment method

`POSTGRES_PASSWORD` and `FIREBASE_SERVICE_ACCOUNT_B64` are `preserve()`. The plan must not print a password or a service-account value. If it wants to set either to a visible literal, stop and do not apply.

```powershell
railway config apply
```

Read the plan again. Confirm only when it matches the list above. Do not pass `--yes`.

Apply creates the services. `db` will crash until step 5 sets the password. The restart policy stops after 10 failures, so set the password before leaving it.

## 5. Set the two secrets

Generate a URL-safe password. Letters and digits only, so it can sit in `DATABASE_URL` without encoding. Do not reuse `fh_pass`. The database user is already `fh_app`, not `fh_user`.

```powershell
$pgPass = -join ((48..57 + 65..90 + 97..122) | Get-Random -Count 32 | ForEach-Object { [char]$_ })
railway variable set --service db "POSTGRES_PASSWORD=$pgPass"
$pgPass = $null
```

That command stays in your PowerShell history. Clear that history entry after it succeeds. Prefer the dashboard if you do not want the password on the command line: service `db` → Variables → `POSTGRES_PASSWORD`.

The Firebase key is the Admin SDK JSON for project `familyhealth-672a0`. It is gitignored. Do not commit it.

```powershell
$b64 = [Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\path\to\service-account.json"))
railway variable set --service api "FIREBASE_SERVICE_ACCOUNT_B64=$b64"
$b64 = $null
```

Clear that history entry too. The dashboard path is service `api` → Variables → `FIREBASE_SERVICE_ACCOUNT_B64`. The process throws `FIREBASE_SERVICE_ACCOUNT_B64 is required` and never listens if this is empty.

Setting a variable redeploys that service.

## 6. Confirm the private database URL

```powershell
railway variable list --service api
```

`DATABASE_URL` must use host `db.railway.internal` and port `5432`. It must not contain `rlwy.net`, a public proxy host, or the dev password `fh_pass`.

Do not paste the resolved URL into git, chat, or `comms-log/`. The shape, with the password left out, is:

```text
postgres://fh_app:<password>@db.railway.internal:5432/familyhealth
```

`PORT` on `api` is set by Railway. Do not add it. The process already reads `process.env.PORT`.

These are the api variables:

| Variable | Value |
|----------|--------|
| `DATABASE_URL` | Private reference above. Already in `.railway/railway.ts`. |
| `FIREBASE_PROJECT_ID` | `familyhealth-672a0`. Already in the file. |
| `FIREBASE_SERVICE_ACCOUNT_B64` | Owner secret from step 5. |
| `NODE_ENV` | `production`. The Dockerfile also sets this. |
| `PORT` | Leave unset. Railway injects it. |

These are the db variables:

| Variable | Value |
|----------|--------|
| `POSTGRES_DB` | `familyhealth` |
| `POSTGRES_USER` | `fh_app` |
| `POSTGRES_PASSWORD` | Owner secret from step 5. |
| `RAILWAY_RUN_UID` | `0` |

On service `db` → Settings → Networking: no generated domain, no TCP proxy. Public networking is the API only.

## 7. Deploy the API image

`backend/Dockerfile` no longer copies `/app/migrations`. That directory is not in the repo (the TypeORM files live in `src/migrations/` and compile into `dist/`). The old `COPY` fails the image build. `railway up` uploads this checkout, so you do not need to push first.

> **GOV-03 (2026-12-07):** for every deploy after the initial setup, use `deploy/railway-deploy.ps1` from a clean checkout of the base tip. Do not run `railway up` by hand. The command below documents what the script runs.

```powershell
railway up ./backend --path-as-root --service api
```

Watch the build log. It must say it is using the Dockerfile. The first successful boot waits on Postgres and Firebase, so the health check timeout is 300 seconds.

If the log says the Dockerfile was not found, run the same command without `--path-as-root`.

Do not deploy `backend/docker-compose.prod.yml`. That file is the VPS shape.

## 8. Public URL and health check

`railway up` does not publish a domain.

```powershell
railway domain --service api
```

Run that only for `api`. Do not run it for `db`. Do not run `railway tcp-proxy create`.

Then:

```powershell
curl.exe https://<printed-host>.up.railway.app/
```

A healthy process returns `Hello World!` with HTTP 200. That is `GET /` in `backend/src/app.controller.ts`.

A 502 while the deploy is still starting is normal. Check:

```powershell
railway logs --service api
railway logs --service db
railway deployment list --service api
```

This checkout could not call that URL. There is no project yet.

## 9. After the trial

On the trial end date, or when the $5 grant hits zero:

1. Open https://railway.com/workspace/plans
2. Switch to Free. Do not add a card. Do not choose Hobby.
3. Redeploy `api` with `deploy/railway-deploy.ps1`.
4. Confirm `db` still has its volume and no public proxy.

## Hand-off

B-11 (Backend) runs `npm run migration:run` against this database. `db.railway.internal` does not resolve on a laptop. A temporary public TCP proxy is the way through, and it comes off when the command finishes. That proxy is not part of B-09 or B-10. Leave port 5432 closed.

B-12 (Android) points the release build at the `https://<api>.up.railway.app` host from step 8. Do not use `http://`.

## If apply is unavailable

Use the dashboard only as a fallback. Same names, same image, same limits.

1. https://railway.com/new → empty project `familyhealth`. No card.
2. **+ New** → **Docker Image**. Image:

   ```text
   timescale/timescaledb:latest-pg15@sha256:6343bdc87ca132c6b53acb26113a6bad1821d188fa39975a745f32ddd9757634
   ```

   Name the service `db`.
3. Right-click the canvas → volume. Attach it to `db`. Mount path `/var/lib/postgresql/data`. Leave the size at the plan default (0.5 GB). Do not grow it.
4. On `db`, set the four variables in the table above. No public domain. No TCP proxy.
5. **+ New** → **Empty Service**. Name it `api`. Root stays empty because `railway up --path-as-root` uploads `backend/` as the build root. Builder: Dockerfile. Health check path `/`, timeout 300.
6. Set the api variables. `DATABASE_URL` is the private string from step 6, with the real password.
7. Continue at step 7 above.
