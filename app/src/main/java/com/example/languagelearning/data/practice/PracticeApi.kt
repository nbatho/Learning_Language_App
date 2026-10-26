package com.example.languagelearning.data.practice

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface PracticeApi {

    @GET("practice/writing-prompts")
    suspend fun listWritingPrompts(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<PracticePromptDto>>


    @GET("practice/speaking-prompts")
    suspend fun listSpeakingPrompts(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<PracticePromptDto>>


    @POST("practice/sessions")
    suspend fun startPracticeSession(
        @Header("Authorization") bearer: String,
        @Body body: StartPracticeRequest
    ): ApiResponse<PracticeSessionDto>


    @GET("practice/sessions/{sessionId}")
    suspend fun getPracticeSession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String
    ): ApiResponse<PracticeSessionDto>


    @POST("practice/sessions/{sessionId}/abandon")
    suspend fun abandonPracticeSession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String
    ): ApiResponse<PracticeSessionDto>


    @POST("practice/self-practice")
    suspend fun recordSelfPractice(
        @Header("Authorization") bearer: String,
        @Body body: RecordSelfPracticeRequest
    ): ApiResponse<ReceiptDto>
}
