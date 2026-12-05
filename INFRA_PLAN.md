# FamilyHealth — Infrastructure Plan

**Tickets:** D-04 (free-tier research), D-05 (this plan), D-06 (Firebase audit)
**Author:** Cloud SRE
**Date checked:** 2026-12-05
**Spend rule:** $0. No credit card on any provider. A cap must stop the service, not bill the Owner.
**Status:** Proposal for the Owner. Nothing in this document has been provisioned.

## Decision

| Layer | Choice | Why |
|-------|--------|-----|
| Database | Railway Free, Docker service `timescale/timescaledb:latest-pg15` | Same image as local compose. Community TimescaleDB, which the migrations require. 0.5 GB volume, no card, data kept when the monthly credit runs out. |
| Compute | Railway Free, second service, existing `backend/Dockerfile` | Sits on the same private network as the database. NestJS stays off the public Postgres port. |
| Auth | Firebase Spark, project `familyhealth-672a0`, email/password only | Already built. No card. Phone auth and a Blaze upgrade are out. |

Do not use Railway's one-click Postgres. That is stock Postgres and the current migrations will fail on it.

Render Free is the best compute-only host in this survey. It is not the choice, because the database cannot move there without either losing TimescaleDB or publishing Postgres to the internet. Fly.io is rejected. Supabase and Neon are rejected for this schema.

## What the backend needs

The API is NestJS on Node 22 (`backend/Dockerfile`). It listens on `process.env.PORT` or 3000. Production does not turn on Swagger. TypeORM runs with `synchronize: false`. Migrations do not run on boot. A deploy has to run `npm run migration:run` once, from a laptop, with `DATABASE_URL` set.

Required environment for the API:

| Variable | Purpose |
|----------|---------|
| `DATABASE_URL` | Private Railway hostname. Not the public proxy. |
| `FIREBASE_PROJECT_ID` | `familyhealth-672a0` |
| `FIREBASE_SERVICE_ACCOUNT_B64` | Base64 of the Admin SDK JSON. Already gitignored. |
| `NODE_ENV` | `production` |
| `PORT` | Set by Railway. The process already reads it. |

`GET /` returns a plain string and is the health check.

Local and prod compose both run `timescale/timescaledb:latest-pg15`. Prod compose (`backend/docker-compose.prod.yml`) is a VPS shape: Timescale, API, nginx, certbot. That file is the wrong target for a free tier. Leave it for a later paid machine. This plan does not edit it.

## TimescaleDB: plain Postgres does not suffice

Checked against the migrations and `backend/src/trends/trends.service.ts`.

| Feature | Where | Apache-2 | Community | Plain Postgres |
|---------|--------|----------|-----------|----------------|
| `create_hypertable` on `bp_readings`, `glucose_readings`, `metrics` | migrations 004, 005, 006 | Yes | Yes | Fails |
| Continuous aggregates `bp_daily`, `glucose_daily` | migrations 004, 005 | No | Yes | Fails |
| `add_continuous_aggregate_policy` | migrations 004, 005 | No | Yes | Fails |
| Columnstore compression and `add_compression_policy` | migrations 004, 005 | No | Yes | Fails |
| Month, quarter, and year trends read `bp_daily` / `glucose_daily` | `trends.service.ts` | Needs the views | Needs the views | Those queries fail |

Week trends already use ordinary `GROUP BY` on the raw tables. Month, quarter, and year do not.

Neon documents this limit directly: the `timescaledb` extension on Neon is Apache-2 only, and compression is not available (Neon docs, `timescaledb` extension, updated 2026-11-25). Supabase documents the same limit: projects get TimescaleDB Apache-2, and Community features are not available. Supabase also deprecates the extension on Postgres 17 and tells hypertable users to move to `pg_partman` (Supabase docs, `timescaledb` extension, read 2026-12-05).

A household of manual BP and glucose readings does not need hypertables, continuous aggregates, or compression. The row count is small. Rewriting those migrations to plain Postgres, then using Neon Free, is a reasonable later ticket. It is a Backend change. This plan does not require it, and it does not pretend the current SQL will run on plain Postgres.

Tiger Cloud has a beta free service that includes TimescaleDB (Tiger Data docs, "Create a Tiger Cloud service", read 2026-12-05). The same page does not state the storage cap, whether a card is required, or whether the free service enables continuous aggregates and compression. It is hosted only in `us-east-1`, excludes pooling and backups, and goes read-only at its storage limit. Not chosen. Re-check that page before anyone opens an account.

## Database comparison

Prices and limits below were read on 2026-12-05 from the vendor pages named in Sources.

| | Supabase Free | Neon Free | Railway Free (chosen) | Render Free Postgres |
|--|---------------|-----------|------------------------|----------------------|
| Price | $0 | $0 | $0, $5 usage credit per month | $0 |
| Card | Pricing page does not require a paid plan to start | Not required | Not required | Not required to create a free instance |
| Engine | Postgres, Apache-2 Timescale on PG15 only | Postgres, Apache-2 Timescale | Any Docker image. Run Community Timescale ourselves | Stock Postgres. No Timescale |
| Fits current migrations | No | No | Yes, with the Community image | No |
| Storage | 500 MB, shared CPU, 500 MB RAM | 1 GB per project, 20 GB account cap | One volume, 0.5 GB | 1 GB |
| Idle behavior | Paused after 7 days with too little activity. Data kept, restore from the dashboard | Compute suspends after 5 minutes. Data kept | Sleeps after 5–10 minutes without outbound traffic. Wakes on the next connection. Data kept | Expires 30 days after creation. Deleted 14 days later unless upgraded |
| Backups | None | 6-hour restore window, 1 snapshot | None on Free | None |
| Other caps | 2 active projects, 5 GB egress, 50,000 auth MAU, 1 GB file storage | 100 projects, 100 CU-hours per project per month, 5 GB egress per project, scale-to-zero cannot be disabled | 1 project, 3 services, 1 vCPU and 0.5 GB RAM each. Credit shared with compute | One free database per workspace |
| Over the cap | Restricted, not billed, while you stay on Free | Compute suspends until next month. Data not deleted | Services stop until next cycle. Volume kept | Expiry deletes the database |
| Verdict | Reject | Reject for this schema | Choose | Reject |

Neon would be the right database if the schema were plain Postgres or Apache-2 hypertables only: no card, 1 GB, no expiry delete, scale to zero. The continuous-aggregate and compression statements in migrations 004 and 005 block it.

Supabase Free is a worse plain-Postgres host than Neon for this app (half the disk, 7-day pause, no backups) and it still cannot run the Community SQL. Its auth product is unused. FamilyHealth auth stays on Firebase.

## Compute comparison

| | Render Free | Railway Free (chosen) | Fly.io |
|--|-------------|------------------------|--------|
| Price | $0 | $0, $5 usage credit per month | $0 only inside a small credit |
| Card | Not required. Without one, extra bandwidth suspends the service instead of billing | Not required. Credit spent means services stop | No-card credit is $1 and lasts 7 days. The monthly $5 requires a card |
| What you can run | Web service from a Dockerfile. 0.1 CPU, 512 MB RAM | Docker service. Up to 1 vCPU, 0.5 GB RAM | Machines, volumes, Managed Postgres, drawn from the credit |
| Idle | Spins down after 15 minutes with no inbound HTTP. Wake is about a minute. Spun-down time does not use the 750 hour quota | Sleeps after 5–10 minutes without outbound traffic, including an open database connection | The monthly plan is described as always-on inside the $5 |
| Hours | 750 free instance hours per workspace per month | The $5 is the cap. Railway's own table says $5 covers about 500 MB RAM always-on, or 0.25 vCPU always-on, or 100 GB egress. A real service spends all three at once | At $5 of usage the org moves to pay-as-you-go and keeps running |
| Disk | No persistent disk on a free web service | One 0.5 GB volume per project | Volumes are billed against the credit |
| TLS | `onrender.com` plus custom domains | `*.up.railway.app` only. Custom domains need the $5 Hobby plan | Included, then billed past the credit |
| Private network to a free DB | A free web service cannot receive private traffic. It can call a Render datastore, and that datastore expires in 30 days | Services in the project share a private network | Managed Postgres is on the same account and spends the same credit |
| Over the cap, no card | Suspend until next month | Stop until next cycle. Data kept | With a card, billing continues. Without a card, the $1 trial ends |
| Verdict | Best pure app host. Rejected here so Postgres stays private | Choose, paired with the Timescale container | Reject |

Fly.io fails the spend rule. The free-plan doc (read 2026-12-05) says a new account gets $1 with no card, and $5 per month only after a card is added. The pricing page says that at $5 the organization moves to pay-as-you-go and keeps running. That is a bill. Do not create a Fly organization for FamilyHealth.

Render stays the fallback if the Owner later approves a Backend ticket that removes Community-only SQL and moves the database to Neon. The API could then be a Render Free web service, with `DATABASE_URL` pointing at Neon over TLS. That split is not this plan.

## Chosen layout

One Railway project, Free plan, no payment method.

1. Service `db`. Image `timescale/timescaledb:latest-pg15`. Volume mounted at `/var/lib/postgresql/data`. Environment: `POSTGRES_DB=familyhealth`, plus a generated user and password. Do not reuse `fh_user` / `fh_pass` from the dev compose file. Do not enable the public TCP proxy.
2. Service `api`. Deploy `backend/Dockerfile`. Private `DATABASE_URL` to `db`. Firebase variables above. Health check path `/`.
3. Public URL is the API only: `https://<api>.up.railway.app`. Android release builds already refuse cleartext except `10.0.2.2` (`network_security_config.xml`). That hostname is HTTPS, so it matches the release rule. Pointing `API_BASE_URL` at it is an Android ticket, not this one.

Before the first deploy, pin the Timescale image to a specific tag. `latest-pg15` can move the extension version under a volume that already has data.

After signup, Railway starts a 30-day Trial. Trial volumes are deleted 30 days after the trial credit expires unless the account has moved on. Switch the workspace to the Free plan before that window. Free keeps the volume when the monthly $5 runs out. The Trial does not.

Migrations: from a laptop, with the private or a temporary connection string, run `npm run migration:run` in `backend/`. Remove any temporary public proxy when the command finishes. Do not leave port 5432 open.

### Capacity for this app

A BP or glucose row is well under 1 KB. Ten readings a day for five people, both types, is on the order of 40,000 rows a year. That does not fill 0.5 GB. The `metrics` JSONB table is the one that can grow, because it is the Health Connect firehose. If the volume fills, writes fail and the data already stored stays. That is the signal to approve a paid disk, not a surprise invoice.

0.5 GB RAM is enough for this NestJS process and for Timescale at that row count. It is not enough for a busy Health Connect ingest plus compression jobs plus the API on one container. They are separate services, each with its own 0.5 GB cap.

### The sleep risk

Railway sleeps a service that has no outbound traffic, and it treats an open database connection as a reason to stay awake. TypeORM keeps a pool open. If the API process stays up and holds that pool, both services stay awake, the $5 is spent on RAM, and both stop until the next cycle.

That stop is the zero-spend behavior. It is also a mid-month outage if the pool never lets them sleep. Accepted for discovery and for a single household pilot. A later Backend ticket can lower the pool idle timeout so the API goes quiet. This plan does not change `backend/src/`.

Continuous-aggregate jobs run only while Postgres is up. After a sleep, month and longer trends can lag until the policy catches up. Week trends read raw rows and do not depend on that job.

### What the Owner must not do

- Do not add a payment method on Railway, Render, Fly.io, Neon, Supabase, or Firebase.
- Do not enable Railway's public database proxy and leave it on.
- Do not turn on Firebase phone auth, Cloud Storage, or the Blaze plan.
- Do not point the Android app at `http://` for a release build.

## Firebase production config audit (D-06)

The Firebase console was not opened. This audit is the repo, the runbook, and Firebase's published Spark rules. Items marked "console" need the Owner.

### What is true in the repo

| Check | Result |
|-------|--------|
| Project id | `familyhealth-672a0`, named in `RUNBOOK.md` and `TODO.md`. The API reads `FIREBASE_PROJECT_ID` from the environment. It is not hardcoded in application code. |
| Admin SDK | `backend/src/config/firebase.config.ts` requires `FIREBASE_SERVICE_ACCOUNT_B64`. Missing value throws at startup. The key file and `backend/.env` are gitignored. |
| Client config | `app/build.gradle.kts` applies the Google Services plugin and depends on Firebase Auth and Firebase Storage. `google-services.json` is gitignored and is not in this worktree. A build of this checkout cannot reach Firebase until the Owner puts that file back locally. |
| Sign-in methods in code | Email and password only. `LoginViewModel` calls `signInWithEmailAndPassword` and `createUserWithEmailAndPassword`. No Google, phone, or anonymous provider in the client. |
| Where health data lives | Postgres, behind Nest guards that check the Firebase uid and the household. Firestore is not used. Firebase security rules do not protect BP or glucose rows. |
| Storage | The Android dependency is present. No Kotlin code uploads to Firebase Storage. `photo_url` is a text column. The API sets `storageBucket` to `{project}.appspot.com` and nothing in this repo writes to it. |
| Rules files | No `firebase.json`, `firestore.rules`, or `storage.rules` in the repo. |
| App Check | Not integrated. |
| Release signing | `signingConfigs.release` exists only when `local.properties` has `STORE_FILE`. The keystore is not in git. `TODO.md` still has the release SHA-1 item unchecked. |
| Cleartext | Allowed only for `10.0.2.2`. A production API must be HTTPS. |

### SHA-1

Email/password sign-in does not check the app certificate. A missing SHA-1 does not block the login screen that exists today.

SHA-1 and SHA-256 are required before Google Sign-In, and the Play App Signing certificate must be registered before a store build uses Google APIs that check the app identity. There is no release keystore in the repo, and there is no `google-services.json` here to inspect for an `oauth_client` certificate hash. This audit cannot say what the console currently lists.

Owner, when a release keystore exists: add its SHA-1 and SHA-256 under the Android app `com.familyhealth`. Add the debug keystore fingerprints only for machines that need Google Sign-In during development. Do not commit the keystore or `google-services.json`.

### Auth providers

Keep Email/Password enabled. Turn every other provider off, in particular Phone, which requires the Blaze plan and sends SMS at a per-message price.

Spark needs no payment method (Firebase billing docs, "Firebase pricing plans", updated 2026-12-03). Email and social sign-in are no-cost products. Stay on Spark. Do not upgrade to Blaze to "be ready" for Storage. The app does not upload files. Several 2026 pricing write-ups say new Cloud Storage and phone auth require Blaze. This audit did not need to settle that, because the app uses neither.

Password-reset mail on Spark is quota-limited. A family pilot will not hit it. If reset mail starts failing, that is a quota, not a reason to add a card without the Owner agreeing.

### Security rules

Because the client never reads Firestore or Storage, open rules would still be a hole if those products exist and the default was left in test mode. The repo cannot prove the console state.

Owner, in the Firebase console for `familyhealth-672a0`:

1. Confirm the plan is Spark and no billing account is linked.
2. Authentication → Sign-in method: Email/Password on. Google, Phone, Anonymous, and any other provider off.
3. If Firestore or Realtime Database exists: rules deny all reads and writes, or delete the database. The API does not use them.
4. If a Storage bucket exists: rules deny all, or delete the bucket. Confirm nothing in production depends on `photo_url` being a Storage download URL. Today the client never uploads.
5. Confirm the Android app id is `com.familyhealth`.
6. Restrict the Android API key to that app id when the SHA-1 list is real. Do not paste the key or the service account into git or into this file.

Authorized domains for Firebase Auth matter once the API or a web page uses Firebase JS. The Android client uses the native SDK and the Nest API verifies ID tokens with the Admin SDK. No extra auth domain is required for that path.

### Audit gaps

- Console clicks were not performed. The six Owner checks above are the remainder of D-06.
- `google-services.json` was not reviewed because it is not in the worktree.
- No SHA fingerprint was computed. There is no keystore in the repo to read.

## Out of scope

- Creating the Railway project, setting variables, or running migrations.
- Editing `backend/src/`, `app/src/`, or the compose files.
- A plain-Postgres migration so the database can move to Neon.
- A custom domain. Free Railway does not include one. `up.railway.app` is enough until the Owner approves Hobby ($5 a month, card required).
- Backups. Free Railway has none. For a pilot, the Owner can take a manual `pg_dump` from a laptop. A schedule is a later ticket.

## Sources

Read 2026-12-05.

- Neon plans and Free quotas: https://neon.com/docs/introduction/plans and https://neon.com/docs/extensions/timescaledb
- Supabase pricing: https://supabase.com/pricing
- Supabase TimescaleDB edition and the Postgres 17 deprecation: https://supabase.com/docs/guides/database/extensions/timescaledb
- Railway Free plan: https://docs.railway.com/pricing/free-plan
- Render Free: https://render.com/docs/free
- Fly.io Free plan: https://docs.fly.io/about/free-plan and https://fly.io/pricing/
- Tiger Cloud free service (beta, limits not published on that page): https://www.tigerdata.com/docs/use-timescale/latest/services
- TimescaleDB Apache-2 versus Community (continuous aggregates and compression are Community): https://www.tigerdata.com/docs/get-started/choose-your-path/timescaledb-editions/
- Firebase Spark, no payment method required: https://firebase.google.com/docs/projects/billing/firebase-pricing-plans
