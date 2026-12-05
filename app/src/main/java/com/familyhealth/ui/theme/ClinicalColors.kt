package com.familyhealth.ui.theme

import androidx.compose.ui.graphics.Color

object ClinicalColors {
    // BP bands — ACC/AHA 2017, classified on worse of systolic or diastolic
    val BpNormal    = Color(0xFF4CAF50)  // sys < 120 AND dia < 80
    val BpElevated  = Color(0xFFFFC107)  // sys 120–129 AND dia < 80
    val BpStage1    = Color(0xFFFF9800)  // sys 130–139 OR dia 80–89
    val BpStage2    = Color(0xFFF44336)  // sys ≥ 140 OR dia ≥ 90
    val BpCrisis    = Color(0xFF9C27B0)  // sys > 180 OR dia > 120

    // Glucose bands — ADA Standards of Medical Care 2024 (fasting reference)
    val GlucoseLow      = Color(0xFF2196F3)  // < 70 mg/dL
    val GlucoseNormal   = Color(0xFF4CAF50)  // 70–99 mg/dL
    val GlucoseElevated = Color(0xFFFFC107)  // 100–125 mg/dL
    val GlucoseHigh     = Color(0xFFF44336)  // ≥ 126 mg/dL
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

fun glucoseColor(valueMgdl: Float): Color = when {
    valueMgdl < 70  -> ClinicalColors.GlucoseLow
    valueMgdl < 100 -> ClinicalColors.GlucoseNormal
    valueMgdl < 126 -> ClinicalColors.GlucoseElevated
    else            -> ClinicalColors.GlucoseHigh
}

fun glucoseLabel(valueMgdl: Float): String = when {
    valueMgdl < 70  -> "Low"
    valueMgdl < 100 -> "Normal"
    valueMgdl < 126 -> "Elevated"
    else            -> "High"
}
