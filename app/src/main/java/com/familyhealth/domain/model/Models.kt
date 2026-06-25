package com.familyhealth.domain.model

import com.familyhealth.data.local.entity.SyncStatus

data class Subject(
    val id: String,
    val householdId: String,
    val name: String,
    val dob: String?,
    val sex: String?,
    val relation: String?,
    val avatarUrl: String?,
    val syncStatus: SyncStatus,
)

data class BpReading(
    val id: String,
    val subjectId: String,
    val ts: Long,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int?,
    val arm: String?,
    val position: String?,
    val source: String,
    val photoUrl: String?,
    val note: String?,
    val syncStatus: SyncStatus,
)

data class GlucoseReading(
    val id: String,
    val subjectId: String,
    val ts: Long,
    val valueMgdl: Float,
    val mealContext: String,
    val source: String,
    val photoUrl: String?,
    val note: String?,
    val syncStatus: SyncStatus,
)

enum class MealContext(val key: String, val label: String) {
    FASTING("fasting", "Fasting"),
    PRE_MEAL("pre_meal", "Pre-Meal"),
    POST_MEAL("post_meal", "Post-Meal"),
    RANDOM("random", "Random"),
    BEDTIME("bedtime", "Bedtime"),
}
