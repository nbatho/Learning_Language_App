package com.example.languagelearning.data.practice

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface PracticeApi {
    /** GET /api/v2/practice/writing-prompts; authenticated; scaffold only. */
    @GET("practice/writing-prompts")
    suspend fun listWritingPrompts(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<PracticePromptDto>>

    /** GET /api/v2/practice/speaking-prompts; authenticated; scaffold only. */
    @GET("practice/speaking-prompts")
    suspend fun listSpeakingPrompts(
        @Header("Authorization") bearer: String,
        @Query("courseId") courseId: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<PracticePromptDto>>

    /** POST /api/v2/practice/sessions; authenticated. */
    @POST("practice/sessions")
    suspend fun startPracticeSession(
        @Header("Authorization") bearer: String,
        @Body body: StartPracticeRequest
    ): ApiResponse<PracticeSessionDto>

    /** GET /api/v2/practice/sessions/:sessionId; authenticated. */
    @GET("practice/sessions/{sessionId}")
    suspend fun getPracticeSession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String
    ): ApiResponse<PracticeSessionDto>

    /** POST /api/v2/practice/sessions/:sessionId/abandon; authenticated. */
    @POST("practice/sessions/{sessionId}/abandon")
    suspend fun abandonPracticeSession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String
    ): ApiResponse<PracticeSessionDto>

    /** POST /api/v2/practice/self-practice; authenticated; scaffold only. */
    @POST("practice/self-practice")
    suspend fun recordSelfPractice(
        @Header("Authorization") bearer: String,
        @Body body: RecordSelfPracticeRequest
    ): ApiResponse<ReceiptDto>
}
