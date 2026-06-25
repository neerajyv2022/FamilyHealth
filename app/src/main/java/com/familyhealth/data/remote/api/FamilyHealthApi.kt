package com.familyhealth.data.remote.api

import com.familyhealth.data.remote.dto.CreateBpReadingRequest
import com.familyhealth.data.remote.dto.CreateGlucoseReadingRequest
import com.familyhealth.data.remote.dto.CreateSubjectRequest
import retrofit2.Response
import retrofit2.http.*

interface FamilyHealthApi {

    @POST("subjects")
    suspend fun createSubject(@Body body: CreateSubjectRequest): Response<Unit>

    @POST("bp")
    suspend fun createBpReading(@Body body: CreateBpReadingRequest): Response<Unit>

    @POST("glucose")
    suspend fun createGlucoseReading(@Body body: CreateGlucoseReadingRequest): Response<Unit>

    @GET("trends/bp/{subjectId}")
    suspend fun getBpTrend(
        @Path("subjectId") subjectId: String,
        @Query("range") range: String,
    ): Response<List<Map<String, Any>>>

    @GET("trends/glucose/{subjectId}")
    suspend fun getGlucoseTrend(
        @Path("subjectId") subjectId: String,
        @Query("range") range: String,
    ): Response<List<Map<String, Any>>>
}
