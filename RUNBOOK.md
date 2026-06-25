# FamilyHealth — How to Run the App

## Prerequisites

| Tool | Version | Check |
|------|---------|-------|
| Docker Desktop | Latest | `docker --version` |
| Android Studio | Hedgehog+ | — |
| Java 17+ | 17 or 21 | `java -version` |

---

## One-time Setup

### 1. Firebase Service Account Key

1. Go to [Firebase Console](https://console.firebase.google.com) → `familyhealth-672a0`
2. Project Settings → Service Accounts → **Generate new private key**
3. Download the JSON file (e.g. `familyhealth-firebase-adminsdk-xxxx.json`)
4. Base64-encode it (run in PowerShell):
   ```powershell
   [Convert]::ToBase64String([IO.File]::ReadAllBytes("C:\Users\neera\Downloads\familyhealth-firebase-adminsdk-xxxx.json")) | Set-Clipboard
   ```

### 2. Create the Backend `.env` File

Copy the example and fill in your values:

```
backend\.env
```

Contents:
```env
DATABASE_URL=postgres://fh_user:fh_pass@db:5432/familyhealth
FIREBASE_PROJECT_ID=familyhealth-672a0
FIREBASE_SERVICE_ACCOUNT_B64=<paste base64 from clipboard>
```

> The `.env` file is git-ignored — never commit it.

### 3. Install Docker Desktop

Download from [docker.com](https://www.docker.com/products/docker-desktop/) and install.  
Verify: `docker --version`

---

## Running the Backend (Every Time)

1. **Open Docker Desktop** and wait for it to show "Engine running"

2. **Start the containers** (from the repo root or `backend/` folder):
   ```powershell
   cd backend
   docker compose up
   ```
   First run takes ~5 minutes to pull images and install npm packages.  
   Subsequent runs start in ~10 seconds.

3. **Confirm it's ready** — look for this line in the logs:
   ```
   [NestApplication] Nest application successfully started
   ```

4. **API is live at:** `http://localhost:3000`

### Stopping the Backend
```powershell
# In the terminal running docker compose, press Ctrl+C
# Or from another terminal:
docker compose down
```

---

## Running the Android App

1. Open the project in Android Studio
2. Let Gradle sync finish
3. Select an emulator (API 26+) or connect a physical device
4. Click **Run** (▶)

The app connects to the backend at `http://10.0.2.2:3000` (the Android emulator's alias for `localhost`).

---

## API Endpoints

| Method | Route | Description |
|--------|-------|-------------|
| POST | `/auth/register` | Register / link Firebase user |
| GET | `/subjects` | List household members |
| POST | `/subjects` | Add a member |
| POST | `/bp` | Log blood pressure reading |
| GET | `/bp/:subjectId` | Get BP history |
| POST | `/glucose` | Log glucose reading |
| GET | `/glucose/:subjectId` | Get glucose history |
| GET | `/trends/bp/:subjectId` | BP trend data |
| GET | `/trends/glucose/:subjectId` | Glucose trend data |

---

## Troubleshooting

**Port 5432 already in use**
```powershell
docker compose down
docker compose up
```

**API can't connect to DB**  
Wait a few more seconds — the API starts before the DB healthcheck passes on slow machines.

**`FIREBASE_SERVICE_ACCOUNT_B64` error**  
Re-encode the JSON key and update `backend/.env`.

**Android app can't reach backend**  
Make sure Docker is running and use `10.0.2.2:3000` (not `localhost`) in the emulator.