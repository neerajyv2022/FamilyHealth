# FamilyHealth — Health App UI/UX Guidelines

## Target Users
- **Primary:** Adults 40-70 tracking blood pressure and glucose (often for diabetes/hypertension)
- **Secondary:** Family caregivers managing readings for elderly parents or children
- **Key insight:** Many users have reduced vision, less tech comfort, and use the app under stress (doctor's office, after a bad reading)

## Design Principles

### 1. Clinical Clarity Over Decoration
- Use clean, minimal layouts — no decorative gradients or playful animations
- Every screen should answer ONE question clearly (What's my latest reading? Am I trending better?)
- White/light backgrounds with high-contrast text (WCAG AA minimum, AAA preferred)
- Numbers should be LARGE — BP readings in 32sp+ font, glucose in 28sp+

### 2. Color Language (Clinical Colors)
Medical apps use color to convey clinical meaning, not branding:

| Color | Meaning | Hex (Light) | Use |
|-------|---------|-------------|-----|
| Green | Normal/Healthy | #2E7D32 | BP < 120/80, Glucose 70-100 |
| Yellow/Amber | Elevated/Caution | #F9A825 | BP 120-129/80, Glucose 100-125 |
| Orange | High/Warning | #EF6C00 | BP 130-139/80-89, Glucose 126-180 |
| Red | Critical/Danger | #C62828 | BP ≥ 140/90, Glucose > 180 or < 54 |
| Blue | Informational | #1565C0 | Neutral data, sync status, timestamps |
| Gray | Inactive/Historical | #757575 | Past readings, disabled states |

Dark mode: Desaturate slightly, maintain contrast ratios. Never use pure red on pure black.

### 3. Blood Pressure Display Patterns
- Always show systolic/diastolic as "120/80" format with units "mmHg"
- Include pulse when available
- Color-code the entire reading card based on clinical category
- Show the AHA (American Heart Association) category label: Normal, Elevated, High Stage 1, High Stage 2, Crisis
- Trend arrow (↑↓→) next to the reading comparing to 7-day average

### 4. Glucose Display Patterns
- Show value with units "mg/dL" (or mmol/L based on locale)
- Context matters: fasting vs post-meal vs random — always show the context tag
- Color-code based on range (see color table)
- Time since last meal is crucial context

### 5. Chart/Trends Best Practices
- **Line charts** for BP trends (dual lines: systolic top, diastolic bottom, shaded area between)
- **Scatter plot or line** for glucose with meal markers
- Always show reference range bands (green zone, yellow zone, red zone) as background
- Default to 30-day view, offer 7d/30d/90d/1yr toggles
- Touch a data point to see the full reading detail
- Label axes clearly: dates on X, values on Y with units
- Minimum 44dp touch targets for all interactive elements

### 6. Dashboard Layout
- **Hero card:** Latest reading (largest element, color-coded)
- **Trend sparkline:** 7-day mini chart inline
- **Quick stats:** Average, min, max for the period
- **Action button:** "Log New Reading" — prominent FAB or top action
- **Family switcher:** If household mode, show member tabs/chips at top

### 7. Accessibility Requirements
- Minimum touch target: 48dp × 48dp (Android recommendation)
- Font scaling: Support up to 200% system font size without layout breaking
- Screen reader: All readings must have contentDescription ("Blood pressure 128 over 82, elevated")
- Color is never the ONLY indicator — always pair with text labels or icons
- High contrast mode support

### 8. Sync Status Patterns
- **Synced:** Small green checkmark, subtle
- **Pending:** Blue cloud-upload icon with "Syncing..." text
- **Failed:** Red warning icon with "Tap to retry" — never silently fail
- **Offline:** Gray cloud-off icon, "Will sync when online"
- Keep sync status small and secondary — don't alarm users about infrastructure

### 9. Reading Entry Flow
- Minimal steps: Select member → Enter values → (Optional) Add notes → Save
- Large number input fields (not a tiny text box)
- Validate in real-time: "That systolic value seems unusually high. Please verify."
- After save: Show the reading card with clinical category, offer "Log Another"
- Remember the last selected family member

### 10. Empty States
- First-time user: Show a friendly illustration + "Log your first reading" CTA
- No readings for a member: "No readings yet for [Name]. Start tracking to see trends."
- No trends data: "Need at least 3 readings to show trends. Keep logging!"

### 11. Navigation
- Bottom navigation: Dashboard | Log | History | Trends | Settings
- Each family member's data is accessible via a persistent member switcher (chips or dropdown)
- Back navigation should never lose unsaved reading data

### 12. Jetpack Compose Specifics
- Use `MaterialTheme.colorScheme` with custom clinical colors in ClinicalColors.kt
- Prefer `LazyColumn` for reading lists
- Use `AnimatedVisibility` for expand/collapse on reading cards
- Charts: Consider Vico (Compose-native charting) or MPAndroidChart with Compose wrapper
- Use `rememberSaveable` for form state to survive configuration changes
