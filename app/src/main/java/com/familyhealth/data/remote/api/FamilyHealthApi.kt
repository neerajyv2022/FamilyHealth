package com.familyhealth.data.remote.api

import com.familyhealth.data.remote.dto.AcceptInviteRequest
import com.familyhealth.data.remote.dto.CreateBpReadingRequest
import com.familyhealth.data.remote.dto.CreateGlucoseReadingRequest
import com.familyhealth.data.remote.dto.CreateInviteRequest
import com.familyhealth.data.remote.dto.CreateInviteResponse
import com.familyhealth.data.remote.dto.CreateSubjectRequest
import com.familyhealth.data.remote.dto.InvitePreviewResponse
import com.familyhealth.data.remote.dto.RegisterRequest
import com.familyhealth.data.remote.dto.RegisterResponse
import com.familyhealth.data.remote.dto.SessionResponse
import com.familyhealth.data.remote.dto.SubjectResponse
import com.familyhealth.data.remote.dto.BpReadingResponse
import com.familyhealth.data.remote.dto.GlucoseReadingResponse
import retrofit2.Response
import retrofit2.http.*

interface FamilyHealthApi {

    @GET("auth/me")
    suspend fun getMe(): Response<SessionResponse>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("subjects")
    suspend fun createSubject(@Body body: CreateSubjectRequest): Response<Unit>

    @POST("bp")
    suspend fun createBpReading(@Body body: CreateBpReadingRequest): Response<Unit>

    @POST("glucose")
    suspend fun createGlucoseReading(@Body body: CreateGlucoseReadingRequest): Response<Unit>

    @GET("subjects")
    suspend fun getSubjects(): Response<List<SubjectResponse>>

    @GET("bp/{subjectId}")
    suspend fun getBpReadings(
        @Path("subjectId") subjectId: String,
        @Query("limit") limit: Int = 200,
    ): Response<List<BpReadingResponse>>

    @GET("glucose/{subjectId}")
    suspend fun getGlucoseReadings(
        @Path("subjectId") subjectId: String,
        @Query("limit") limit: Int = 200,
    ): Response<List<GlucoseReadingResponse>>

    @GET("trends/bp/{subjectId}")
    suspend fun getBpTrend(
        @Path("subjectId") subjectId: String,
        @Query("range") range: String,
    ): Response<List<Map<String, Any>>>

    @GET("trends/glucose/{subjectId}")
    suspend fun getGlucoseTrend(
        @Path("subjectId") subjectId: String,
        @Query("range") range: String,
        @Query("mealContext") mealContext: String? = null,
    ): Response<List<Map<String, Any>>>

    @POST("invites")
    suspend fun createInvite(@Body body: CreateInviteRequest): Response<CreateInviteResponse>

    @GET("invites/{token}")
    suspend fun validateInvite(@Path("token") token: String): Response<InvitePreviewResponse>

    @POST("invites/{token}/accept")
    suspend fun acceptInvite(
        @Path("token") token: String,
        @Body body: AcceptInviteRequest,
    ): Response<RegisterResponse>
}
