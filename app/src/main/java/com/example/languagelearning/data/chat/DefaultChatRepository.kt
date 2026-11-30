package com.example.languagelearning.data.chat

import com.example.languagelearning.core.network.apiCall
import com.example.languagelearning.core.network.mapData
import com.example.languagelearning.core.network.requireConfirmation
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.ChatMessage
import com.example.languagelearning.domain.model.ChatReply
import com.example.languagelearning.domain.model.ChatSession
import com.example.languagelearning.domain.model.Paged
import com.example.languagelearning.domain.repository.ChatRepository

class DefaultChatRepository(
    private val api: ChatApi,
    private val session: SessionManager,
) : ChatRepository {

    override suspend fun getCurrentSession(languageCode: String, courseId: String?): ChatSession =
        apiCall(404 to "Không tìm thấy ngôn ngữ hoặc khóa học.") {
            session.authorized { bearer ->
                api.getCurrentSession(bearer, languageCode, courseId).mapData { it.toDomain() }
            }
        }

    override suspend fun listSessions(
        languageCode: String?,
        status: String?,
        limit: Int?,
        cursor: String?,
    ): Paged<ChatSession> = apiCall {
        session.authorized { bearer ->
            api.listSessions(bearer, languageCode, status, limit, cursor).mapData { it.toChatSessions() }
        }
    }

    override suspend fun createSession(
        languageCode: String,
        courseId: String?,
        title: String?,
    ): ChatSession = apiCall(404 to "Không tìm thấy ngôn ngữ hoặc khóa học.") {
        session.authorized { bearer ->
            api.createSession(bearer, CreateChatSessionRequestDto(languageCode, courseId, title))
                .mapData { it.toDomain() }
        }
    }

    override suspend fun listMessages(
        sessionId: String,
        order: String,
        limit: Int?,
        cursor: String?,
    ): Paged<ChatMessage> = apiCall(404 to "Không tìm thấy phiên trò chuyện này.") {
        session.authorized { bearer ->
            api.listMessages(bearer, sessionId.trim(), order, limit, cursor).mapData { it.toChatMessages() }
        }
    }

    override suspend fun sendMessage(
        sessionId: String,
        content: String,
        clientRequestId: String?,
    ): ChatReply = apiCall(
        400 to "Tin nhắn chưa thể xử lý. Hãy thử diễn đạt lại nhé.",
        404 to "Không tìm thấy phiên trò chuyện này.",
        409 to "Phiên trò chuyện đã lưu trữ hoặc yêu cầu bị trùng.",
        429 to "Bạn gửi tin quá nhanh hoặc đã hết lượt hôm nay. Hãy thử lại sau.",
        503 to "Dịch vụ AI tạm thời chưa sẵn sàng. Bản nháp vẫn còn trong ô soạn.",
    ) {
        session.authorized { bearer ->
            api.sendMessage(bearer, sessionId.trim(), SendChatMessageRequestDto(content.trim(), clientRequestId))
                .mapData { it.toDomain() }
        }
    }

    override suspend fun updateSession(
        sessionId: String,
        title: String?,
        status: String?,
    ): ChatSession = apiCall(404 to "Không tìm thấy phiên trò chuyện này.") {
        session.authorized { bearer ->
            api.updateSession(bearer, sessionId.trim(), UpdateChatSessionRequestDto(title, status))
                .mapData { it.toDomain() }
        }
    }

    override suspend fun deleteSession(sessionId: String) =
        apiCall(404 to "Không tìm thấy phiên trò chuyện này.") {
            session.authorized { bearer ->
                api.deleteSession(bearer, sessionId.trim()).requireConfirmation()
            }
        }
}
