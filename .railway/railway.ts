import {
  defineRailway,
  empty,
  image,
  preserve,
  project,
  service,
  volume,
} from "railway/iac";

// Manifest list for timescale/timescaledb:latest-pg15 on Docker Hub,
// read 2026-12-05. The tag was pushed 2026-07-16. autoUpdates is off so a
// later push of latest-pg15 cannot move the extension under an existing volume.
const TIMESCALE_IMAGE =
  "timescale/timescaledb:latest-pg15@sha256:6343bdc87ca132c6b53acb26113a6bad1821d188fa39975a745f32ddd9757634";

// Private hostname only. Do not add a public domain or a TCP proxy on db.
// Railway one-click Postgres is stock Postgres and is not used here.
const DATABASE_URL =
  "postgres://${{db.POSTGRES_USER}}:${{db.POSTGRES_PASSWORD}}@${{db.RAILWAY_PRIVATE_DOMAIN}}:5432/${{db.POSTGRES_DB}}";

export default defineRailway(() => {
  // Free and Trial cap this at 0.5 GB. The pricing table lists that cap as 500 MB.
  const data = volume("db-data", {
    sizeMB: 500,
  });

  const db = service("db", {
    source: image(TIMESCALE_IMAGE, {
      autoUpdates: { type: "disabled" },
    }),
    volumeMounts: {
      "/var/lib/postgresql/data": data,
    },
    deploy: {
      restartPolicyType: "ON_FAILURE",
      restartPolicyMaxRetries: 10,
    },
    env: {
      POSTGRES_DB: "familyhealth",
      POSTGRES_USER: "fh_app",
      // Owner sets this in Railway after the first apply. Not the dev password.
      POSTGRES_PASSWORD: preserve(),
      // Volume is mounted as root. The image entrypoint must start as root
      // so it can chown the data directory, then drop to the postgres user.
      RAILWAY_RUN_UID: "0",
    },
  });

  const api = service("api", {
    source: empty(),
    build: {
      builder: "DOCKERFILE",
      dockerfilePath: "Dockerfile",
    },
    healthcheck: "/",
    healthcheckTimeout: 300,
    deploy: {
      restartPolicyType: "ON_FAILURE",
      restartPolicyMaxRetries: 10,
    },
    env: {
      DATABASE_URL,
      FIREBASE_PROJECT_ID: "familyhealth-672a0",
      // Owner sets this in Railway. The process throws at startup without it.
      FIREBASE_SERVICE_ACCOUNT_B64: preserve(),
      NODE_ENV: "production",
      // PORT is injected by Railway. Do not set it here.
    },
  });

  return project("familyhealth", {
    resources: [db, data, api],
  });
});
