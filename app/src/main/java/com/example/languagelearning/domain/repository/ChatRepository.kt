package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.ChatMessage
import com.example.languagelearning.domain.model.ChatReply
import com.example.languagelearning.domain.model.ChatSession
import com.example.languagelearning.domain.model.Paged

interface ChatRepository {
    suspend fun getCurrentSession(languageCode: String, courseId: String? = null): ChatSession

    suspend fun listSessions(
        languageCode: String? = null,
        status: String? = null,
        limit: Int? = 20,
        cursor: String? = null,
    ): Paged<ChatSession>

    suspend fun createSession(
        languageCode: String,
        courseId: String? = null,
        title: String? = null,
    ): ChatSession

    suspend fun listMessages(
        sessionId: String,
        order: String = "asc",
        limit: Int? = 50,
        cursor: String? = null,
    ): Paged<ChatMessage>

    suspend fun sendMessage(
        sessionId: String,
        content: String,
        clientRequestId: String? = null,
    ): ChatReply

    suspend fun updateSession(
        sessionId: String,
        title: String? = null,
        status: String? = null,
    ): ChatSession

    suspend fun deleteSession(sessionId: String)
}
