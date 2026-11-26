package com.example.languagelearning.data.game

import com.example.languagelearning.core.network.apiCall
import com.example.languagelearning.core.network.mapData
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.GameRepository

private const val GAMES_LOCKED = "Bạn cần ghi danh khóa học và có chức năng Trò chơi được mở."
private const val SESSION_GONE = "Lượt chơi không còn trên máy chủ. Hãy bắt đầu lượt mới."

class DefaultGameRepository(
    private val api: GameApi,
    private val session: SessionManager,
) : GameRepository {
    // 409 on start: the course has no published topic with at least two taught words.
    override suspend fun startSession(command: StartSessionCommand) = apiCall(403 to GAMES_LOCKED,
        404 to "Không tìm thấy khóa học đã phát hành.", 409 to "Khóa học chưa có đủ từ vựng để chơi.") {
        session.authorized { api.startSession(it, command.copy(courseId = command.courseId.trim()).toRequest()).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun getSession(sessionId: String) = apiCall(403 to GAMES_LOCKED, 404 to SESSION_GONE) {
        session.authorized { api.getSession(it, sessionId.trim()).mapData { dto -> dto.toDomain() } }
    }

    // 409: the session has ended (time up / finished) or this question already has an answer.
    override suspend fun submitAnswer(sessionId: String, command: SubmitGameAnswerCommand) = sendAnswer(sessionId, command.toRequest())

    internal suspend fun sendAnswer(sessionId: String, body: SubmitAnswerRequest) = apiCall(403 to GAMES_LOCKED,
        404 to SESSION_GONE, 409 to "Lượt chơi đã kết thúc hoặc câu này đã được trả lời.", 422 to "Đáp án không thuộc câu hỏi này.") {
        session.authorized { api.submitAnswer(it, sessionId.trim(), body).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun finishSession(sessionId: String) = apiCall(403 to GAMES_LOCKED, 404 to SESSION_GONE) {
        session.authorized { api.finishSession(it, sessionId.trim()).mapData { dto -> dto.toDomain() } }
    }
}
