# Backend Engineer — 2026-12-07

## BUG-1 / BUG-2 backend fixes

- Added `GET /auth/me` behind `FirebaseTokenGuard`. It returns the backend user ID, household ID, display name, and household mode; an authenticated Firebase user without a backend row receives `404 USER_NOT_REGISTERED`.
- Kept the existing unique constraint on `users.firebase_uid`. Registration now creates the household, user, and optional individual subject in one database transaction. A duplicate-key race rolls back the losing household and returns the row created by the winning request.
- Set Express `trust proxy` to `1` for Railway and raised `POST /auth/register` to 20 requests per minute.

Commits:
- `d49f946` feat(auth): add read-only current user endpoint
- `383fc73` fix(auth): handle concurrent user registration
- `d512fdf` fix(auth): trust proxy and raise registration throttle
