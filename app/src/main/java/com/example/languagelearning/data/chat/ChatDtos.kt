package com.example.languagelearning.data.chat

import com.example.languagelearning.core.network.Page
import com.example.languagelearning.core.network.mapRequired
import com.example.languagelearning.core.network.requireField
import com.example.languagelearning.core.network.requireInstant
import com.example.languagelearning.domain.model.ChatMessage
import com.example.languagelearning.domain.model.ChatReply
import com.example.languagelearning.domain.model.ChatSession
import com.example.languagelearning.domain.model.Paged

data class CreateChatSessionRequestDto(
    val languageCode: String,
    val courseId: String? = null,
    val title: String? = null,
)

data class SendChatMessageRequestDto(
    val content: String,
    val clientRequestId: String? = null,
)

data class UpdateChatSessionRequestDto(
    val title: String? = null,
    val status: String? = null,
)

data class ChatSessionDto(
    val id: String?,
    val languageCode: String?,
    val courseId: String?,
    val title: String?,
    val status: String?,
    val messageCount: Int?,
    val lastMessageAt: String?,
    val createdAt: String?,
    val updatedAt: String?,
)

data class ChatMessageDto(
    val id: String?,
    val sessionId: String?,
    val sequenceNo: Int?,
    val role: String?,
    val content: String?,
    val replyToMessageId: String?,
    val createdAt: String?,
)

data class ChatReplyResultDto(
    val session: ChatSessionDto?,
    val userMessage: ChatMessageDto?,
    val assistantMessage: ChatMessageDto?,
)

internal fun ChatSessionDto.toDomain(): ChatSession = ChatSession(
    id = id.requireField("id"),
    languageCode = languageCode.requireField("languageCode"),
    courseId = courseId,
    title = title.orEmpty(),
    status = status.requireField("status"),
    messageCount = messageCount.requireField("messageCount"),
    lastMessageAt = lastMessageAt.requireField("lastMessageAt").requireInstant("lastMessageAt"),
    createdAt = createdAt.requireField("createdAt").requireInstant("createdAt"),
    updatedAt = updatedAt.requireField("updatedAt").requireInstant("updatedAt"),
)

internal fun ChatMessageDto.toDomain(): ChatMessage = ChatMessage(
    id = id.requireField("id"),
    sessionId = sessionId.requireField("sessionId"),
    sequenceNo = sequenceNo.requireField("sequenceNo"),
    role = role.requireField("role"),
    content = content.requireField("content"),
    replyToMessageId = replyToMessageId,
    createdAt = createdAt.requireField("createdAt").requireInstant("createdAt"),
)

internal fun ChatReplyResultDto.toDomain(): ChatReply = ChatReply(
    session = session.requireField("session").toDomain(),
    userMessage = userMessage.requireField("userMessage").toDomain(),
    assistantMessage = assistantMessage.requireField("assistantMessage").toDomain(),
)

internal fun Page<ChatSessionDto>.toChatSessions(): Paged<ChatSession> =
    Paged(items.requireField("items").mapRequired { it.toDomain() }, nextCursor)

internal fun Page<ChatMessageDto>.toChatMessages(): Paged<ChatMessage> =
    Paged(items.requireField("items").mapRequired { it.toDomain() }, nextCursor)
