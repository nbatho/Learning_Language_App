package com.example.languagelearning.data.pronunciation

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface PronunciationApi {

    @GET("pronunciation/tasks")
    suspend fun listTasks(
        @Header("Authorization") bearer: String,
        @Query("lessonId") lessonId: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<PronunciationTaskDto>>


    @GET("pronunciation/tasks/{taskId}")
    suspend fun getTask(
        @Header("Authorization") bearer: String,
        @Path("taskId") taskId: String
    ): ApiResponse<PronunciationTaskDto>


    @GET("pronunciation/attempts")
    suspend fun listAttempts(
        @Header("Authorization") bearer: String,
        @Query("taskId") taskId: String? = null,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<PronunciationAttemptDto>>


    @POST("pronunciation/media")
    suspend fun createMedia(
        @Header("Authorization") bearer: String,
        @Body body: CreateMediaRequest
    ): ApiResponse<PronunciationMediaDto>


    @POST("pronunciation/media/{mediaId}/complete")
    suspend fun completeMedia(
        @Header("Authorization") bearer: String,
        @Path("mediaId") mediaId: String
    ): ApiResponse<PronunciationMediaDto>


    @POST("pronunciation/attempts")
    suspend fun createAttempt(
        @Header("Authorization") bearer: String,
        @Body body: CreateAttemptRequest
    ): ApiResponse<PronunciationAttemptDto>


    @GET("pronunciation/attempts/{attemptId}")
    suspend fun getAttempt(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String
    ): ApiResponse<PronunciationAttemptDto>
}
