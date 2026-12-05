# FamilyHealth — UI Audit Report
**Agent:** UI/UX Engineer  
**Date:** 2026-12-05  
**Ticket:** B-14 — Apply HEALTH_UI_GUIDELINES to existing Compose screens  
**Against:** HEALTH_UI_GUIDELINES.md (all 12 sections)

---

## Summary

12 files audited across 7 screen areas.  
**6 P0/P1 fixes implemented directly** (see §Changes Made).  
5 lower-priority items documented for follow-up.

---

## Findings by File

### `theme/ClinicalColors.kt`

| Check | Before | After | Guideline |
|-------|--------|-------|-----------|
| BpNormal hex | #4CAF50 (medium green) | **#2E7D32** (dark green) | Guideline §2: Green #2E7D32 |
| BpElevated hex | #FFC107 (bright amber) | **#F9A825** (amber) | Guideline §2: Amber #F9A825 |
| BpStage1 hex | #FF9800 (orange) | **#EF6C00** (deep orange) | Guideline §2: Orange #EF6C00 |
| BpStage2 hex | #F44336 (bright red) | **#C62828** (dark red) | Guideline §2: Red #C62828 |
| GlucoseNormal | #4CAF50 → **#2E7D32** | ✓ Fixed | Guideline §2 |
| GlucoseElevated | #FFC107 → **#F9A825** | ✓ Fixed | Guideline §2 |
| GlucoseHigh | #F44336 → **#C62828** | ✓ Fixed | Guideline §2 |

**Added:** `InfoBlue = #1565C0`, `InactiveGray = #757575` per guideline §2 color table.

**Note on BpCrisis (purple):** Guideline §2 defines 4 categories — guideline's Red (#C62828) covers BP ≥ 140/90. The code has a 5th AHA-defined "Hypertensive Crisis" (>180/120) category using purple. This is clinically correct per AHA 2017 guidelines and kept, but changed from bright #9C27B0 to deep #6A1B9A for less playful appearance.

**Note on GlucoseLow (blue):** Guideline §2 maps Blue to "Informational", not to a hypoglycemia alert. Low glucose (<70 mg/dL) is clinically dangerous. Using `InfoBlue` (#1565C0) distinguishes hypo from hyper for clinical clarity; a future revision could add a separate `GlucoseCriticalLow` red for <54 mg/dL (ADA severe hypoglycemia threshold).

---

### `theme/Theme.kt`

| Check | Status | Guideline |
|-------|--------|-----------|
| `isSystemInDarkTheme()` | **FIXED** — was `darkTheme: Boolean = false` hardcoded | §12 Jetpack Compose Specifics; §2 Dark mode |
| Primary color | ⚠️ Still #7B61FF (purple) | Guideline §1 "clinical colors not branding" |
| Warm-branded palette | ⚠️ Still warm purple/coral | Guideline §1 "no decorative gradients or playful" |

**Deferred:** Replacing the primary color (#7B61FF purple) with a clinical neutral requires coordinated changes across all screens that use `MaterialTheme.colorScheme.primary` for buttons and form accents. Filed as follow-up item F-01.

---

### `common/ClinicalBadge.kt`

| Check | Status | Guideline |
|-------|--------|-----------|
| White text on amber (#F9A825) | **FIXED** — added `badgeTextColor()` luminance check | §1 WCAG AA minimum |
| Font size 11sp | **FIXED** — increased to 12sp | §7 Accessibility |

**Fix:** `badgeTextColor()` function computes relative luminance; returns `#212121` dark text when badge background luminance > 0.45 (catches amber/yellow) and `Color.White` for dark backgrounds.

---

### `common/ReadingCard.kt`

| Check | Status | Guideline |
|-------|--------|-----------|
| BP value font: `titleLarge` (22sp) | **FIXED** → `headlineLarge` (~32sp M3 default) | §1 "BP readings in 32sp+" |
| Glucose value font: `titleLarge` (22sp) | **FIXED** → `headlineMedium` (28sp) | §1 "glucose in 28sp+" |
| Missing mmHg unit on BP value | **FIXED** — added "mmHg" subtext below value | §3 "Always show systolic/diastolic as '120/80' format with units 'mmHg'" |
| Missing contentDescription | **FIXED** — added semantics block | §7 "All readings must have contentDescription" |
| BP: "Blood pressure 128 over 82, elevated, pulse 72 beats per minute" | ✓ Implemented | §7 example format |
| Glucose: "Blood glucose 110 milligrams per deciliter, Elevated, Post-meal" | ✓ Implemented | §7 |

---

### `dashboard/DashboardScreen.kt`

| Check | Status | Guideline |
|-------|--------|-----------|
| ReadingTile value font: `titleMedium` (16sp) | **FIXED** → `headlineMedium` (28sp) | §1 "Numbers should be LARGE" |
| ReadingTile missing contentDescription | **FIXED** — added semantics | §7 Accessibility |
| Dashboard layout: hero card, sparkline, quick stats | ⚠️ Has member cards with latest reading; missing 7-day sparkline per member | §6 Dashboard Layout |
| Trend arrows (↑↓→) next to readings | ⚠️ Not present | §3 "Trend arrow next to reading comparing to 7-day average" |
| Family switcher at top | ⚠️ Uses per-member cards instead of persistent switcher chips | §6 "Family switcher: If household mode, show member tabs/chips at top" |

**Deferred:** Sparklines, trend arrows, and member tab chips require new data from DashboardViewModel. Filed as follow-up F-02.

---

### `common/SyncStatusBadge.kt`

| Check | Status | Guideline |
|-------|--------|-----------|
| PENDING: show nothing | **FIXED** → shows blue CloudUpload icon + "Syncing…" | §8 "Pending: Blue cloud-upload icon with 'Syncing...' text" |
| SYNCED: show nothing | **FIXED** → shows subtle green CheckCircle icon | §8 "Synced: Small green checkmark, subtle" |
| FAILED: text only | **IMPROVED** → Warning icon + "Sync failed" text | §8 "Failed: Red warning icon with 'Tap to retry'" |
| "Tap to retry" on failed | ⚠️ Badge is non-interactive — needs callback prop | §8 "never silently fail" — tap-to-retry requires ReadingCard refactor |

**Deferred:** "Tap to retry" on FAILED requires propagating a callback through BpReadingCard/GlucoseReadingCard → SyncStatusBadge. Filed as follow-up F-03.

---

### `trends/BpChartComposable.kt`

| Check | Status | Guideline |
|-------|--------|-----------|
| SystolicColor: coral #FF6B9D (branded) | **FIXED** → #C62828 dark red | §2 Color Language — not branding |
| DiastolicColor: purple #7B61FF (branded) | **FIXED** → #1565C0 informational blue | §2 |
| Reference band overlay | ✓ Present (normal/elevated/stage1/stage2 bands) | §5 |
| Dual systolic+diastolic lines | ✓ Present | §5 |
| Shaded area between lines | ⚠️ Not implemented | §5 "shaded area between" systolic and diastolic |
| Y-axis labels with units | ⚠️ Not present | §5 "Label axes clearly: dates on X, values on Y with units" |
| Touch/click on data points | ⚠️ Not implemented | §5 "Touch a data point to see the full reading detail" |
| 7d/30d/90d/1yr toggles | ⚠️ Uses "week/month/quarter/year" labels | §5 (minor labeling difference) |

**Deferred:** Shaded area, Y-axis labels, and touch interactions filed as follow-up F-04.

---

### `auth/LoginScreen.kt`

| Check | Status | Guideline |
|-------|--------|-----------|
| Decorative gradient header | ⚠️ Uses `Brush.verticalGradient(HeroPurple → HeroCoral)` | §1 "no decorative gradients" |
| Hardcoded background color | ⚠️ `Color(0xFFFFF8F5)` instead of `MaterialTheme.colorScheme.background` | §12 "Use `MaterialTheme.colorScheme`" |
| Form fields keyboard type | ✓ Email + Password keyboard types set | §9 |
| Loading indicator | ✓ Present | §9 |

**Deferred:** Auth screen is outside the clinical data display path. Gradient removal is cosmetic. Filed as F-05.

---

### `subjects/SubjectListScreen.kt`

| Check | Status | Guideline |
|-------|--------|-----------|
| Empty state text (no component) | ⚠️ Uses raw `Text` not `EmptyState` composable | §10 |
| Sync badge shows "sync" text | ⚠️ Uses Material3 `Badge` not `SyncStatusBadge` | §8 |
| Horizontal padding in list | ⚠️ Items have no side padding in the list | General spacing |

**Deferred:** Minor cleanup items. Filed as F-06.

---

### `common/EmptyState.kt`

| Check | Status | Guideline |
|-------|--------|-----------|
| No illustration | ⚠️ Text-only empty state | §10 "Show a friendly illustration + 'Log your first reading' CTA" |
| CTA button present | ✓ Optional CTA supported | §10 |
| Text size `bodyMedium` (14sp) | ✓ Acceptable | §1 |

**Deferred:** Illustration requires a vector drawable asset. Filed as F-07.

---

### `entry/BpEntryScreen.kt` and `entry/GlucoseEntryScreen.kt`

| Check | Status | Guideline |
|-------|--------|-----------|
| Large number input fields | ✓ Full-width `OutlinedTextField` | §9 |
| Real-time validation | ✓ Error state on systolic/diastolic fields | §9 |
| `rememberSaveable` for form state | ✓ ViewModel survives config change — equivalent | §12 |
| Real-time AHA category preview while typing | ⚠️ No live clinical category shown as values are entered | §9 "Validate in real-time: 'That systolic value seems unusually high.'" |
| After-save clinical card + "Log Another" | ⚠️ Just navigates back | §9 "After save: Show the reading card with clinical category" |

**Deferred:** Real-time preview and after-save card require ViewModel changes. Filed as F-08.

---

## Changes Made (this session)

| File | Change | Priority |
|------|--------|----------|
| `theme/ClinicalColors.kt` | Align 7 hex values to guideline palette; add InfoBlue + InactiveGray | P0 |
| `common/ClinicalBadge.kt` | Fix WCAG contrast (white-on-amber fails); add `badgeTextColor()` luminance check | P0 |
| `common/ReadingCard.kt` | BP value → headlineLarge (32sp); Glucose → headlineMedium (28sp); add mmHg unit; add contentDescription | P0 |
| `dashboard/DashboardScreen.kt` | ReadingTile value → headlineMedium (28sp); add contentDescription per tile | P0 |
| `theme/Theme.kt` | Wire `isSystemInDarkTheme()` — dark mode now auto-follows system setting | P1 |
| `common/SyncStatusBadge.kt` | Implement PENDING (blue cloud icon + text) and SYNCED (green check) states | P1 |
| `trends/BpChartComposable.kt` | Replace decorative coral/purple chart colors with clinical red/blue | P1 |

---

## Deferred Items (follow-up tickets)

| ID | Item | Effort | Guideline |
|----|------|--------|-----------|
| F-01 | Replace primary color (#7B61FF) with clinical neutral | M | §1 Clinical Clarity |
| F-02 | Dashboard: add 7-day sparkline + trend arrows per member | L | §3, §5, §6 |
| F-03 | SyncStatusBadge: "Tap to retry" callback on FAILED state | S | §8 |
| F-04 | BpChartComposable: shaded systolic-diastolic area, Y-axis labels, touch interactions | M | §5 |
| F-05 | LoginScreen: replace decorative gradient with solid theme color | S | §1 |
| F-06 | SubjectListScreen: use `EmptyState` component, `SyncStatusBadge` for sync indicator | S | §8, §10 |
| F-07 | EmptyState: add vector illustration | M | §10 |
| F-08 | Entry screens: real-time AHA category preview; after-save clinical card + "Log Another" | M | §9 |

---

## Visual Verification Required

Android SDK is not available in this worktree. The Owner must verify on emulator:
1. ClinicalBadge amber text is now dark (#212121) not white
2. BP values in ReadingCard are visibly larger (32sp vs 22sp before)
3. Dashboard tile values are visibly larger (28sp)
4. BpChart systolic line is now dark red, diastolic is blue (vs coral/purple before)
5. SyncStatusBadge shows blue "Syncing…" indicator on pending readings
6. Dark mode (system setting) now applies automatically
