package com.example.languagelearning.data.game

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface GameApi {
    /** POST /api/v2/games/sessions; authenticated; scaffold only. */
    @POST("games/sessions")
    suspend fun startSession(
        @Header("Authorization") bearer: String,
        @Body body: StartSessionRequest
    ): ApiResponse<GameSessionDto>

    /** GET /api/v2/games/sessions/:sessionId; authenticated; scaffold only. */
    @GET("games/sessions/{sessionId}")
    suspend fun getSession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String
    ): ApiResponse<GameSessionDto>

    /** POST /api/v2/games/sessions/:sessionId/answers; authenticated; scaffold only. */
    @POST("games/sessions/{sessionId}/answers")
    suspend fun submitAnswer(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String,
        @Body body: SubmitAnswerRequest
    ): ApiResponse<SubmitAnswerResultDto>

    /** POST /api/v2/games/sessions/:sessionId/finish; authenticated; scaffold only. */
    @POST("games/sessions/{sessionId}/finish")
    suspend fun finishSession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String
    ): ApiResponse<GameSessionDto>
}
