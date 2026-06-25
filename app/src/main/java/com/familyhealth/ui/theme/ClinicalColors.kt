package com.familyhealth.ui.theme

import androidx.compose.ui.graphics.Color

object ClinicalColors {
    // BP bands (systolic reference, ACC/AHA 2017 guidelines)
    val BpNormal    = Color(0xFF4CAF50)  // systolic < 120
    val BpElevated  = Color(0xFFFFC107)  // 120–129
    val BpStage1    = Color(0xFFFF9800)  // 130–139
    val BpStage2    = Color(0xFFF44336)  // ≥ 140
    val BpCrisis    = Color(0xFF9C27B0)  // ≥ 180

    // Glucose bands (fasting reference, ADA standards)
    val GlucoseLow      = Color(0xFF2196F3)  // < 70
    val GlucoseTarget   = Color(0xFF4CAF50)  // 70–99
    val GlucosePreDiab  = Color(0xFFFFC107)  // 100–125
    val GlucoseDiabetic = Color(0xFFF44336)  // ≥ 126
}

fun bpColor(systolic: Int): Color = when {
    systolic >= 180 -> ClinicalColors.BpCrisis
    systolic >= 140 -> ClinicalColors.BpStage2
    systolic >= 130 -> ClinicalColors.BpStage1
    systolic >= 120 -> ClinicalColors.BpElevated
    else            -> ClinicalColors.BpNormal
}

fun bpLabel(systolic: Int): String = when {
    systolic >= 180 -> "Crisis"
    systolic >= 140 -> "Stage 2"
    systolic >= 130 -> "Stage 1"
    systolic >= 120 -> "Elevated"
    else            -> "Normal"
}

fun glucoseColor(valueMgdl: Float): Color = when {
    valueMgdl < 70  -> ClinicalColors.GlucoseLow
    valueMgdl < 100 -> ClinicalColors.GlucoseTarget
    valueMgdl < 126 -> ClinicalColors.GlucosePreDiab
    else            -> ClinicalColors.GlucoseDiabetic
}

fun glucoseLabel(valueMgdl: Float): String = when {
    valueMgdl < 70  -> "Low"
    valueMgdl < 100 -> "Target"
    valueMgdl < 126 -> "Pre-Diab"
    else            -> "Diabetic"
}
