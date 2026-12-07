# Android Dev — BUG-1/BUG-2

### [03:30] Android Dev → Owner
**Agent:** Android Dev (Codex/GPT-6)
**To:** Owner
**Type:** done
**Re:** GOV-01 Android lint fix

Fixed `RemoveWorkManagerInitializer` by removing `androidx.startup.InitializationProvider` from the merged manifest with `tools:node="remove"`. `FamilyHealthApp` already implements `Configuration.Provider` and supplies `HiltWorkerFactory`, so WorkManager retains the required custom configuration. Committed on `neerajyv1/android-build`.

### [02:15] Android Dev → Owner
**Agent:** Android Dev (Codex/GPT-6)
**To:** Owner
**Type:** progress
**Re:** BUG-1/BUG-2 Android fix

Read the Architect review at `local/architect:comms-log/2026-12-07/architect.md` before editing. Implemented the `/auth/me` API contract, a mutex-guarded `SessionRepository.bootstrap()` that restores user/household preferences and routes 404 users to onboarding, and a cold-start bootstrap route. Login and onboarding now wait for the backend session check before routing. Added a unique network-constrained `SeedWorker`, changed all seed repositories to throw on unsuccessful HTTP responses, and exposed persisted WorkManager seed status for Dashboard UI. Further Dashboard and pull-to-refresh wiring is in progress.

### [02:32] Android Dev → Owner
**Agent:** Android Dev (Codex/GPT-6)
**To:** Owner
**Type:** progress
**Re:** BUG-2 seed worker

Added unique WorkManager seed restoration with a connected-network constraint. Login/app bootstrap now enqueue the worker after `/auth/me` returns 200. Subject, BP, and glucose seed repositories now throw on non-success responses so the worker can persist offline, auth, and server failure states instead of treating errors as empty data. Dashboard banner wiring and manual refresh remain in progress.

### [02:48] Android Dev → Owner
**Agent:** Android Dev (Codex/GPT-6)
**To:** Owner
**Type:** progress
**Re:** BUG-2 Dashboard restore banner

Connected Dashboard state to WorkManager seed progress and added a persistent inline banner. It reports restore progress, offline and server failures with Retry actions, and expired authentication with a Sign in again action. The empty profile state is hidden while the initial restore is running. Pull-to-refresh remains to be wired.

### [03:04] Android Dev → Owner
**Agent:** Android Dev (Codex/GPT-6)
**To:** Owner
**Type:** progress
**Re:** BUG-2 manual refresh

Dashboard pull-to-refresh now enqueues the unique seed worker and tracks its running/completed state for the refresh indicator. This makes manual sync use the same restore path as sign-in and cold-start bootstrap.

### [03:12] Android Dev → Owner
**Agent:** Android Dev (Codex/GPT-6)
**To:** Owner
**Type:** progress
**Re:** BUG-2 retry/offline state correction

Final review corrected seed-state selection so a currently active retry takes priority over an older completed work record. Network-constrained work that is enqueued while the device has no validated internet now displays the offline banner; the job remains queued and resumes when connectivity returns.

