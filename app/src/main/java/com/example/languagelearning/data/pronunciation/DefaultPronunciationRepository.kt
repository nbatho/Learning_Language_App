package com.example.languagelearning.data.pronunciation

import com.example.languagelearning.core.network.apiCall
import com.example.languagelearning.core.network.mapData
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PronunciationRepository

/** Media upload is integrated (FE-16); tasks and attempts still throw API_NOT_INTEGRATED until FE-17. */
class DefaultPronunciationRepository(
    private val api: PronunciationApi,
    private val session: SessionManager,
) : PronunciationRepository {
    override suspend fun listTasks(lessonId: String, limit: Int?, cursor: String?): List<PronunciationTask> =
        pendingIntegration("/api/v2/pronunciation/tasks")

    override suspend fun getTask(taskId: String): PronunciationTask =
        pendingIntegration("/api/v2/pronunciation/tasks/:taskId")

    override suspend fun listAttempts(taskId: String?, limit: Int?, cursor: String?): List<PronunciationAttempt> =
        pendingIntegration("/api/v2/pronunciation/attempts")

    override suspend fun createAttempt(command: CreateAttemptCommand): PronunciationAttempt =
        pendingIntegration("/api/v2/pronunciation/attempts")

    override suspend fun getAttempt(attemptId: String): PronunciationAttempt =
        pendingIntegration("/api/v2/pronunciation/attempts/:attemptId")

    override suspend fun createMedia(command: CreateMediaCommand) = apiCall(*mediaErrors) {
        session.authorized { api.createMedia(it, command.toRequest()).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun completeMedia(mediaId: String) = apiCall(*mediaErrors) {
        session.authorized { api.completeMedia(it, mediaId.trim()).mapData { dto -> dto.toDomain() } }
    }
}

private val mediaErrors = arrayOf(
    404 to "Không tìm thấy bản ghi trên máy chủ.",
    409 to "Bản ghi chưa tải lên xong hoặc yêu cầu đã dùng cho bản ghi khác.",
    429 to "Đang có quá nhiều bản ghi chờ tải lên. Hãy thử lại sau ít phút.")
