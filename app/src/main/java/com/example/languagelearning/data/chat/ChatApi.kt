package com.example.languagelearning.data.chat

import com.example.languagelearning.core.network.ApiResponse
import com.example.languagelearning.core.network.ConfirmationDto
import com.example.languagelearning.core.network.Page
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ChatApi {

    @GET("chat/current")
    suspend fun getCurrentSession(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String,
        @Query("courseId") courseId: String? = null,
    ): ApiResponse<ChatSessionDto>

    @GET("chat/sessions")
    suspend fun listSessions(
        @Header("Authorization") bearer: String,
        @Query("languageCode") languageCode: String? = null,
        @Query("status") status: String? = null,
        @Query("limit") limit: Int? = 20,
        @Query("cursor") cursor: String? = null,
    ): ApiResponse<Page<ChatSessionDto>>

    @POST("chat/sessions")
    suspend fun createSession(
        @Header("Authorization") bearer: String,
        @Body body: CreateChatSessionRequestDto,
    ): ApiResponse<ChatSessionDto>

    @GET("chat/sessions/{sessionId}/messages")
    suspend fun listMessages(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String,
        @Query("order") order: String = "asc",
        @Query("limit") limit: Int? = 50,
        @Query("cursor") cursor: String? = null,
    ): ApiResponse<Page<ChatMessageDto>>

    @POST("chat/sessions/{sessionId}/messages")
    suspend fun sendMessage(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String,
        @Body body: SendChatMessageRequestDto,
    ): ApiResponse<ChatReplyResultDto>

    @PATCH("chat/sessions/{sessionId}")
    suspend fun updateSession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String,
        @Body body: UpdateChatSessionRequestDto,
    ): ApiResponse<ChatSessionDto>

    @DELETE("chat/sessions/{sessionId}")
    suspend fun deleteSession(
        @Header("Authorization") bearer: String,
        @Path("sessionId") sessionId: String,
    ): ApiResponse<ConfirmationDto>
}
