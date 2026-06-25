# FamilyHealth — TODO & Pre-publish Checklist

## Before Publishing to Play Store

### Backend & API
- [ ] Deploy backend to a real server (Railway / Render / VPS)
- [ ] Set `API_BASE_URL` in `local.properties` to the production URL
  - Currently: `http://10.0.2.2:3000/` (emulator localhost)
  - Change to: `https://api.your-production-domain.com/`
- [ ] Enable HTTPS on the backend (required — Android blocks plain HTTP in release builds)
- [ ] Set production environment variables on the server (`DATABASE_URL`, `FIREBASE_SERVICE_ACCOUNT_B64`, etc.)
- [ ] Remove `CLEARTEXT` traffic permission from `AndroidManifest.xml` if added during dev

### Android App
- [ ] Generate a release signing keystore (`keytool -genkey ...`) and store it safely — **never commit it**
- [ ] Add keystore details to `local.properties` (not git) and wire up `signingConfigs` in `build.gradle.kts`
- [ ] Bump `versionCode` and `versionName` in `build.gradle.kts` before each release
- [ ] Test a signed release APK on a real physical device before uploading
- [ ] Run `./gradlew bundleRelease` to produce an AAB (Play Store requires AAB, not APK)

### Firebase
- [ ] Add the release SHA-1 fingerprint to Firebase Console → Project Settings → Android app
  - Get it with: `keytool -list -v -keystore your-release-key.jks`
- [ ] Enable only the Firebase Auth sign-in methods you actually use (disable the rest)
- [ ] Review Firebase security rules

### Play Store Listing
- [ ] App icon (512×512 PNG, no alpha)
- [ ] Feature graphic (1024×500 PNG)
- [ ] At least 2 screenshots per device type (phone required, tablet optional)
- [ ] Short description (80 chars max)
- [ ] Full description
- [ ] Privacy policy URL — **required** for any app that handles health data
- [ ] Select correct content rating (health app → complete the questionnaire)
- [ ] Set target audience (18+ recommended given health data)

### Health Data & Privacy
- [ ] Add a Privacy Policy page (Google requires one for health apps)
- [ ] Review Play Store's health & fitness policy — blood pressure / glucose data may require declaration
- [ ] Consider adding a disclaimer: "Not a medical device. Consult a doctor."

---

## In-Progress / Upcoming Features

- [ ] AI family images — senior couple, 30s couple, kid, dog — swap into Landing screen placeholders
- [ ] Trends screen polish
- [ ] History screen polish
- [ ] Push notifications for reading reminders
- [ ] Export readings as CSV / PDF
- [ ] Physical device testing (update `API_BASE_URL` to local network IP e.g. `192.168.x.x:3000`)

---

## Dev Notes

| Thing | Dev value | Prod value |
|-------|-----------|------------|
| `API_BASE_URL` | `http://10.0.2.2:3000/` (emulator) or `http://192.168.x.x:3000/` (physical device) | `https://api.your-domain.com/` |
| Firebase project | `familyhealth-672a0` | same (or separate prod project) |
| DB | Docker on localhost | Managed Postgres (e.g. Supabase, Railway) |
