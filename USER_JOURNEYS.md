# FamilyHealth — User Journeys & Product Vision

## Core Insight
Families already track health data informally (WhatsApp groups, paper logs, BP machine apps that don't share). FamilyHealth replaces that with a shared family dashboard — everyone logs on their device, everyone sees the full picture.

## Target Users
1. **Family health coordinator** — usually a parent/spouse who monitors everyone's readings
2. **Individual member** — logs their own BP/glucose, wants trends and PDF reports
3. **Senior care group** — friends or family who share health data to watch out for each other
4. **Caregiver for elderly parents / young kids** — needs age-appropriate alerts and history

## User Journeys — Ordered by Ship Priority

### Journey 1: Manual Health Logging (MVP — what exists partially)
**Persona:** Any family member
**Flow:**
1. Open app → see my dashboard (today's readings, recent trend)
2. Tap "Add Reading" → pick type (BP / Glucose)
3. Enter values manually (systolic/diastolic/pulse OR glucose level + fasting/post-meal)
4. Optionally add notes ("felt dizzy", "after walk")
5. Save → reading appears on my timeline AND family dashboard
6. Family members see the new reading on their devices

**What exists:** Basic BP/Glucose entry, family invites, sync
**Gaps to validate:** Dashboard view, family-shared feed, notes field, reading types (fasting/post-meal)

---

### Journey 2: OCR — Snap a Reading from Device Screen
**Persona:** Anyone who finds manual entry tedious (most people)
**Flow:**
1. Tap camera icon on "Add Reading" screen
2. Point phone at BP machine LCD / glucometer display
3. App captures image → ML model extracts values (systolic, diastolic, pulse OR glucose)
4. User confirms/edits extracted values → Save
5. Original image stored as evidence/audit trail

**Value:** Removes the biggest friction (typing numbers). Differentiator vs most apps.
**Tech:** On-device ML model (TFLite/MLKit) for LCD digit recognition. Store image in local storage, sync metadata.
**Data opportunity:** Device make/model from image EXIF + LCD layout can identify BP machine brand, measurement frequency patterns.

---

### Journey 3: Trends, Charts & PDF Export
**Persona:** Health coordinator, anyone visiting a doctor
**Flow:**
1. Open "Trends" tab → see BP/Glucose chart over time (week/month/3mo/year/all)
2. Toggle between family members or view all on one chart
3. Tap "Export PDF" → generates a clean medical-style report
4. Share PDF via WhatsApp / email / print for doctor visit

**What exists:** TrendsService in backend (with the fixed SQL), basic chart composable
**Gaps:** PDF generation, multi-member overlay, time range selector, WhatsApp share intent

---

### Journey 4: Family Dashboard — Shared View
**Persona:** Family health coordinator (the "responsible person")
**Flow:**
1. Open app → "Family" tab shows all members in a card layout
2. Each card: member name, last reading, trend arrow (up/down/stable), alert badge if abnormal
3. Tap a member → see their full history and trends
4. Push notification if any member's reading is in danger zone (e.g., BP > 180/120)
5. Coordinator can add notes/reminders for a member ("take medicine at 9pm")

**Value:** Replaces the WhatsApp group. Everyone sees everything. Coordinator can act.
**Key design:** "At a glance" — the coordinator should know everyone's status in 3 seconds.

---

### Journey 5: Predictive Insights (Location + Weather + Patterns)
**Persona:** Any member, especially seniors and caregivers
**Flow:**
1. App collects reading history + location + weather data passively
2. "Insights" tab shows patterns: "Your BP tends to spike on cold mornings"
3. Proactive alerts: "Temperature dropping tomorrow — monitor your BP"
4. Seasonal reminders: "Flu season approaching — consider vaccination" (age-appropriate)
5. For kids: growth/vaccine schedule reminders based on age

**Tech:** Weather API + location + historical readings → simple pattern detection initially, ML model later.
**Ship later:** This is a v2/v3 feature. Needs enough data history first.

---

### Journey 6: Health Connect Integration (Sleep, Steps, Activity)
**Persona:** Members who wear fitness trackers / smartwatches
**Flow:**
1. Settings → "Connect Health Data" → authorize Google Health Connect / Apple HealthKit
2. App pulls: sleep duration/quality, daily steps, activity minutes
3. Dashboard enriched: "You slept 5h and your BP was high next morning" correlations
4. Family dashboard shows activity level alongside health readings

**Tech:** Android Health Connect API, Apple HealthKit (if iOS later)
**Ship later:** After core logging + dashboard are solid.

---

### Journey 7: Medical Reports & Document Storage
**Persona:** Caregiver managing family medical history
**Flow:**
1. Tap "Add Report" → take photo or upload PDF of lab report / prescription
2. App extracts key values (OCR + ML): cholesterol, HbA1c, kidney function, etc.
3. Values added to member's health timeline
4. Original document stored and searchable
5. "Doctor Visit" mode: generate a summary of all recent readings + reports

**Ship later:** Complex ML, regulatory considerations around medical data.

---

## Data & Revenue Thinking (speculative, not for build)

### Data Signals (from normal app usage)
- **Device identification:** BP machine brand/model from OCR images → market research on device penetration
- **Measurement frequency:** How often users measure → proxy for health consciousness / condition severity
- **Demographics:** Age groups, family structure, location → population health patterns
- **Financial tiering:** Device brand + measurement frequency + family size → purchasing power signals

### Revenue Models to Explore Later
- **Freemium:** Free for 1 member, paid for family (5+ members)
- **Anonymized aggregate data:** Sell population health trends to insurers/pharma (with consent, anonymized)
- **Premium features:** AI insights, unlimited PDF exports, priority OCR processing
- **B2B:** Employer wellness programs, senior care facilities
- **NOT selling the app itself** — data and services are the play

### Marketing Channels (later)
- AI-generated health tip videos for WhatsApp forwards
- WhatsApp group integration (share readings directly)
- Word of mouth through family networks (inherently viral — you invite your family)

---

## Recommended Ship Phases

### Phase 1: MVP Polish (Sprint 3) — "Replace the WhatsApp Group"
- Journey 1 fully working (manual logging with notes, fasting/post-meal types)
- Journey 4 basic (family dashboard — cards with last reading + trend arrow)
- Journey 3 basic (charts with time range, single member)
- Fix any remaining UI/UX issues from B-14 audit

### Phase 2: Differentiator — "Snap Your Reading"
- Journey 2 (OCR from BP machine / glucometer LCD)
- Journey 3 complete (PDF export, multi-member overlay, WhatsApp share)
- Journey 4 complete (push notifications for danger zones, coordinator notes)

### Phase 3: Intelligence — "Your Health, Predicted"
- Journey 5 (weather + location + pattern insights)
- Journey 6 (Health Connect — sleep, steps)
- Vaccine/medication reminders by age group

### Phase 4: Platform — "Your Family's Health Record"
- Journey 7 (medical report upload + extraction)
- Full Health Connect integration (activity data)
- Doctor visit summary generation
- B2B / enterprise features

---

## Owner Answers (2026-12-06)
1. **Primary user:** Whoever logs into the app is the primary user. Dashboard visible to all in that family group. No separate "coordinator" role — everyone is equal.
2. **Platform:** Android only for MVP.
3. **Target market:** India-first (Owner is India-based). Global later.
4. **OCR model:** Use whatever cheap/available option exists (Google ML Kit). Do not build custom.
5. **Family size:** Mostly individuals. Some will create families of 4-5 members. 2-3 will actively add readings, rest sporadically. Design for the individual first, family as an add-on.
