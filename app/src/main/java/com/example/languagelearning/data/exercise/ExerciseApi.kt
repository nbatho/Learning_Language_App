package com.example.languagelearning.data.exercise

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface ExerciseApi {
    /** GET /api/v2/exercises/lessons/:lessonId; authenticated. */
    @GET("exercises/lessons/{lessonId}")
    suspend fun listLessonExercises(
        @Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String
    ): ApiResponse<List<ExerciseDto?>>

    /** GET /api/v2/exercises/attempts/:attemptId; authenticated. */
    @GET("exercises/attempts/{attemptId}")
    suspend fun getAttempt(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String
    ): ApiResponse<LessonAttemptDto>

    /** GET /api/v2/exercises/:exerciseId; authenticated. */
    @GET("exercises/{exerciseId}")
    suspend fun getExercise(
        @Header("Authorization") bearer: String,
        @Path("exerciseId") exerciseId: String
    ): ApiResponse<ExerciseDto>

    /** POST /api/v2/exercises/:exerciseId/attempts; authenticated. */
    @POST("exercises/{exerciseId}/attempts")
    suspend fun submitAnswer(
        @Header("Authorization") bearer: String,
        @Path("exerciseId") exerciseId: String,
        @Body body: SubmitAnswerRequest
    ): ApiResponse<AnswerResultDto>

    /** POST /api/v2/exercises/lessons/:lessonId/attempts; authenticated. */
    @POST("exercises/lessons/{lessonId}/attempts")
    suspend fun submitLessonAttempt(
        @Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String,
        @Body body: SubmitLessonRequest
    ): ApiResponse<LessonSubmissionResultDto>
}
