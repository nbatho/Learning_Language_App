package com.example.languagelearning.domain.model

data class ChatSession(
    val id: String,
    val languageCode: String,
    val courseId: String?,
    val title: String,
    val status: String,
    val messageCount: Int,
    val lastMessageAt: String,
    val createdAt: String,
    val updatedAt: String,
)

data class ChatMessage(
    val id: String,
    val sessionId: String,
    val sequenceNo: Int,
    val role: String,
    val content: String,
    val replyToMessageId: String?,
    val createdAt: String,
)

data class ChatReply(
    val session: ChatSession,
    val userMessage: ChatMessage,
    val assistantMessage: ChatMessage,
)
