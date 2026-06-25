package com.familyhealth.data.remote.dto

data class CreateBpReadingRequest(
    val subjectId: String,
    val ts: String,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int?,
    val arm: String?,
    val position: String?,
    val source: String,
    val photoUrl: String?,
    val note: String?,
    val syncId: String,
)

data class CreateGlucoseReadingRequest(
    val subjectId: String,
    val ts: String,
    val valueMgdl: Float,
    val mealContext: String,
    val source: String,
    val photoUrl: String?,
    val note: String?,
    val syncId: String,
)

data class CreateSubjectRequest(
    val name: String,
    val dob: String?,
    val sex: String?,
    val relation: String?,
    val avatarUrl: String?,
    val syncId: String,
)
