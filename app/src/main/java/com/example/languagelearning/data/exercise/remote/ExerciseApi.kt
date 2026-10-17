package com.example.languagelearning.data.exercise.remote

import com.example.languagelearning.core.network.ApiResponse
import com.example.languagelearning.domain.model.*
import com.google.gson.JsonElement
import retrofit2.http.*

/** Function names and request shapes follow exercises.contract.js. */
interface ExerciseApi {
    @GET("exercises/lessons/{lessonId}") suspend fun listLessonExercises(@Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String): ApiResponse<List<Exercise>>
    @GET("exercises/{exerciseId}") suspend fun getExercise(@Header("Authorization") bearer: String,
        @Path("exerciseId") exerciseId: String): ApiResponse<Exercise>
    @POST("exercises/{exerciseId}/attempts") suspend fun submitAnswer(@Header("Authorization") bearer: String,
        @Path("exerciseId") exerciseId: String, @Body body: SubmitAnswerRequest): ApiResponse<AnswerResult>
    @POST("exercises/lessons/{lessonId}/attempts") suspend fun submitLessonAttempt(@Header("Authorization") bearer: String,
        @Path("lessonId") lessonId: String, @Body body: SubmitLessonRequest): ApiResponse<LessonSubmissionResult>
    @GET("exercises/attempts/{attemptId}") suspend fun getAttempt(@Header("Authorization") bearer: String,
        @Path("attemptId") attemptId: String): ApiResponse<LessonAttempt>
}

data class SubmitAnswerRequest(val sessionId: String, val contentVersion: Int, val value: JsonElement,
    val clientRequestId: String, val retryOfAnswerId: String?)
data class SubmittedExercise(val exerciseId: String, val value: JsonElement)
data class SubmitLessonRequest(val contentVersion: Int, val clientRequestId: String, val answers: List<SubmittedExercise>)
