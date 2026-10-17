package com.example.languagelearning.data.practice.remote

import com.example.languagelearning.core.network.ApiResponse
import com.example.languagelearning.domain.model.PracticeSession
import retrofit2.http.*

/** The three session operations needed by the objective exercise flow in practice.contract.js. */
interface PracticeApi {
    @POST("practice/sessions") suspend fun startPracticeSession(@Header("Authorization") bearer: String,
        @Body body: StartPracticeRequest): ApiResponse<PracticeSession>
    @GET("practice/sessions/{sessionId}") suspend fun getPracticeSession(@Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String): ApiResponse<PracticeSession>
    @POST("practice/sessions/{sessionId}/abandon") suspend fun abandonPracticeSession(@Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String): ApiResponse<PracticeSession>
}
data class StartPracticeRequest(val lessonId: String, val contentVersion: Int, val clientRequestId: String)
