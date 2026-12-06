package com.familyhealth.ui.theme

import androidx.compose.ui.graphics.Color

object ClinicalColors {
    // BP bands — ACC/AHA 2017, classified on worse of systolic or diastolic
    // Colors align with HEALTH_UI_GUIDELINES clinical palette
    val BpNormal    = Color(0xFF2E7D32)  // sys < 120 AND dia < 80  — guideline Green
    val BpElevated  = Color(0xFFF9A825)  // sys 120–129 AND dia < 80 — guideline Amber
    val BpStage1    = Color(0xFFEF6C00)  // sys 130–139 OR dia 80–89 — guideline Orange
    val BpStage2    = Color(0xFFC62828)  // sys ≥ 140 OR dia ≥ 90   — guideline Red
    val BpCrisis    = Color(0xFF6A1B9A)  // sys > 180 OR dia > 120  — deep purple (AHA crisis)

    // Glucose bands — ADA Standards of Medical Care 2024 (fasting reference)
    val GlucoseLow      = Color(0xFF1565C0)  // < 70 mg/dL  — guideline Blue (informational)
    val GlucoseNormal   = Color(0xFF2E7D32)  // 70–99 mg/dL — guideline Green
    val GlucoseElevated = Color(0xFFF9A825)  // 100–125 mg/dL — guideline Amber
    val GlucoseHigh     = Color(0xFFC62828)  // ≥ 126 mg/dL — guideline Red

    // Vitals accent
    val Pulse = Color(0xFFE91E63)

    // Informational / UI state colors
    val InfoBlue = Color(0xFF1565C0)   // sync status, timestamps, neutral data
    val InactiveGray = Color(0xFF757575) // past readings, disabled states

    // Surface tints — lighter backgrounds behind clinical values (light mode)
    val BpNormalSurface    = Color(0xFFE8F5E9)
    val BpElevatedSurface  = Color(0xFFFFF8E1)
    val BpStage1Surface    = Color(0xFFFFF3E0)
    val BpStage2Surface    = Color(0xFFFFEBEE)
    val BpCrisisSurface    = Color(0xFFF3E5F5)

    val GlucoseLowSurface      = Color(0xFFE3F2FD)
    val GlucoseNormalSurface   = Color(0xFFE8F5E9)
    val GlucoseElevatedSurface = Color(0xFFFFF8E1)
    val GlucoseHighSurface     = Color(0xFFFFEBEE)
}

fun bpColor(systolic: Int, diastolic: Int): Color = when {
    systolic > 180 || diastolic > 120 -> ClinicalColors.BpCrisis
    systolic >= 140 || diastolic >= 90 -> ClinicalColors.BpStage2
    systolic >= 130 || diastolic >= 80 -> ClinicalColors.BpStage1
    systolic in 120..129 && diastolic < 80 -> ClinicalColors.BpElevated
    else -> ClinicalColors.BpNormal
}

fun bpLabel(systolic: Int, diastolic: Int): String = when {
    systolic > 180 || diastolic > 120 -> "Crisis"
    systolic >= 140 || diastolic >= 90 -> "Stage 2"
    systolic >= 130 || diastolic >= 80 -> "Stage 1"
    systolic in 120..129 && diastolic < 80 -> "Elevated"
    else -> "Normal"
}

// ADA 2024: fasting Normal < 100, Elevated 100–125, High ≥ 126
// ADA 2024: 2h post-meal Normal < 140, Elevated 140–199, High ≥ 200
fun glucoseColor(valueMgdl: Float, mealContext: String = "fasting"): Color {
    if (valueMgdl < 70f) return ClinicalColors.GlucoseLow
    return if (mealContext == "post_meal") when {
        valueMgdl < 140f -> ClinicalColors.GlucoseNormal
        valueMgdl < 200f -> ClinicalColors.GlucoseElevated
        else             -> ClinicalColors.GlucoseHigh
    } else when {
        valueMgdl < 100f -> ClinicalColors.GlucoseNormal
        valueMgdl < 126f -> ClinicalColors.GlucoseElevated
        else             -> ClinicalColors.GlucoseHigh
    }
}

fun glucoseLabel(valueMgdl: Float, mealContext: String = "fasting"): String {
    if (valueMgdl < 70f) return "Low"
    return if (mealContext == "post_meal") when {
        valueMgdl < 140f -> "Normal"
        valueMgdl < 200f -> "Elevated"
        else             -> "High"
    } else when {
        valueMgdl < 100f -> "Normal"
        valueMgdl < 126f -> "Elevated"
        else             -> "High"
    }
}
