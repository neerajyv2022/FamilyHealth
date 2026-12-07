package com.familyhealth.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SubjectResponse(
    val id: String,
    @SerializedName(value = "householdId", alternate = ["household_id"]) val householdId: String,
    val name: String,
    val dob: String?,
    val sex: String?,
    val relation: String?,
    @SerializedName(value = "avatarUrl", alternate = ["avatar_url"]) val avatarUrl: String?,
)

data class BpReadingResponse(
    val id: String,
    @SerializedName(value = "subjectId", alternate = ["subject_id"]) val subjectId: String,
    val ts: String,
    val systolic: Int,
    val diastolic: Int,
    val pulse: Int?,
    val arm: String?,
    val position: String?,
    val source: String,
    @SerializedName(value = "photoUrl", alternate = ["photo_url"]) val photoUrl: String?,
    val note: String?,
)

data class GlucoseReadingResponse(
    val id: String,
    @SerializedName(value = "subjectId", alternate = ["subject_id"]) val subjectId: String,
    val ts: String,
    @SerializedName(value = "valueMgdl", alternate = ["value_mgdl"]) val valueMgdl: Float,
    @SerializedName(value = "mealContext", alternate = ["meal_context"]) val mealContext: String,
    val source: String,
    @SerializedName(value = "photoUrl", alternate = ["photo_url"]) val photoUrl: String?,
    val note: String?,
)

data class RegisterRequest(
    val householdName: String,
    val displayName: String,
    val mode: String,
)

data class RegisterResponse(
    val userId: String,
    val householdId: String,
    val householdType: String,
    val role: String,
    val created: Boolean,
)

data class SessionResponse(
    val userId: String,
    val householdId: String,
    val householdType: String,
    val role: String,
)

data class CreateInviteRequest(val inviteeName: String?)

data class CreateInviteResponse(val token: String, val expiresAt: String)

data class InvitePreviewResponse(
    val householdName: String,
    val inviterName: String,
    val expiresAt: String,
)

data class AcceptInviteRequest(val displayName: String)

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
