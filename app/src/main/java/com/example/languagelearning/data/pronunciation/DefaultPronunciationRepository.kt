package com.example.languagelearning.data.pronunciation

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PronunciationRepository


class DefaultPronunciationRepository(
    private val api: PronunciationApi,
    private val session: SessionManager,
) : PronunciationRepository {
    override suspend fun listTasks(lessonId: String) = collectPages { cursor ->
        apiCall(*taskErrors) { session.authorized { api.listTasks(it, lessonId.trim(), 100, cursor).mapData { page ->
            Page(page.items.requireField("items").mapRequired { dto -> dto.toDomain() }, page.nextCursor)
        } } }
    }

    override suspend fun getTask(taskId: String) = apiCall(*taskErrors) {
        session.authorized { api.getTask(it, taskId.trim()).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun listAttempts(taskId: String?, limit: Int?, cursor: String?) = apiCall {
        session.authorized { api.listAttempts(it, taskId?.trim(), limit, cursor).mapData { page ->
            PronunciationAttemptPage(page.items.requireField("items").mapRequired { dto -> dto.toDomain() },
                page.nextCursor?.also { c -> if (c.isBlank()) throw invalidResponse("nextCursor") })
        } }
    }

    override suspend fun createAttempt(command: CreateAttemptCommand) = apiCall(
        404 to "Không tìm thấy câu luyện hoặc bản ghi.",
        409 to "Bản ghi chưa sẵn sàng, đã hết hạn hoặc đã được nộp. Hãy ghi âm lại.",
    ) { session.authorized { api.createAttempt(it, command.toRequest()).mapData { dto -> dto.toDomain() } } }

    override suspend fun getAttempt(attemptId: String) = apiCall(404 to "Không tìm thấy lượt phát âm.") {
        session.authorized { api.getAttempt(it, attemptId.trim()).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun createMedia(command: CreateMediaCommand) = apiCall(*mediaErrors) {
        session.authorized { api.createMedia(it, command.toRequest()).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun completeMedia(mediaId: String) = apiCall(*mediaErrors) {
        session.authorized { api.completeMedia(it, mediaId.trim()).mapData { dto -> dto.toDomain() } }
    }
}

private val taskErrors = arrayOf(
    403 to "Bạn cần ghi danh, hoàn thành bài tiên quyết và có chức năng Phát âm được mở cho khóa học.",
    404 to "Không tìm thấy bài học hoặc câu luyện phát âm.")

private val mediaErrors = arrayOf(
    404 to "Không tìm thấy bản ghi trên máy chủ.",
    409 to "Bản ghi chưa tải lên xong hoặc yêu cầu đã dùng cho bản ghi khác.",
    429 to "Đang có quá nhiều bản ghi chờ tải lên. Hãy thử lại sau ít phút.")
