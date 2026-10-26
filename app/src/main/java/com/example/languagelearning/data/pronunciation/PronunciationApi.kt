package com.example.languagelearning.data.pronunciation

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface PronunciationApi {
    /** GET /api/v2/pronunciation/tasks; authenticated; scaffold only. */
    @GET("pronunciation/tasks")
    suspend fun listTasks(
        @Header("Authorization") bearer: String,
        @Query("lessonId") lessonId: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<PronunciationTaskDto>>

    /** GET /api/v2/pronunciation/tasks/:taskId; authenticated; scaffold only. */
    @GET("pronunciation/tasks/{taskId}")
    suspend fun getTask(
        @Header("Authorization") bearer: String,
        @Path("taskId") taskId: String
    ): ApiResponse<PronunciationTaskDto>

    /** GET /api/v2/pronunciation/attempts; authenticated; scaffold only. */
    @GET("pronunciation/attempts")
    suspend fun listAttempts(
        @Header("Authorization") bearer: String,
        @Query("taskId") taskId: String? = null,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<PronunciationAttemptDto>>

    /** POST /api/v2/pronunciation/attempts; authenticated; scaffold only. */
    @POST("pronunciation/attempts")
    suspend fun createAttempt(
        @Header("Authorization") bearer: String,
        @Body body: CreateAttemptRequest
    ): ApiResponse<PronunciationAttemptDto>

    /** GET /api/v2/pronunciation/attempts/:attemptId; authenticated; scaffold only. */
    @GET("pronunciation/attempts/{attemptId}")
    suspend fun getAttempt(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String
    ): ApiResponse<PronunciationAttemptDto>
}
