package com.example.languagelearning.data.exercise

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface ExerciseApi {

    @GET("exercises/lessons/{lessonId}")
    suspend fun listLessonExercises(
        @Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String
    ): ApiResponse<List<ExerciseDto?>>


    @GET("exercises/attempts/{attemptId}")
    suspend fun getAttempt(
        @Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String
    ): ApiResponse<LessonAttemptDto>


    @GET("exercises/{exerciseId}")
    suspend fun getExercise(
        @Header("Authorization") bearer: String,
        @Path("exerciseId") exerciseId: String
    ): ApiResponse<ExerciseDto>


    @POST("exercises/{exerciseId}/attempts")
    suspend fun submitAnswer(
        @Header("Authorization") bearer: String,
        @Path("exerciseId") exerciseId: String,
        @Body body: SubmitAnswerRequest
    ): ApiResponse<AnswerResultDto>


    @POST("exercises/lessons/{lessonId}/attempts")
    suspend fun submitLessonAttempt(
        @Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String,
        @Body body: SubmitLessonRequest
    ): ApiResponse<LessonSubmissionResultDto>
}
