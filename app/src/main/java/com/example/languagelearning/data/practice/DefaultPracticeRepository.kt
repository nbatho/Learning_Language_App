package com.example.languagelearning.data.practice

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PracticeRepository

private val practiceErrors = arrayOf(
    403 to "Bạn chưa có quyền luyện bài học này. Kiểm tra ghi danh, bài tiên quyết và kỹ năng được mở.",
    404 to "Không tìm thấy phiên luyện hoặc bài học có thể truy cập.",
    409 to "Trạng thái phiên hoặc phiên bản bài học đã thay đổi. Hãy đồng bộ lại phiên.",
    422 to "Bài học chưa có bài tập khách quan phù hợp để mở phiên luyện.")

private val selfPracticeErrors = arrayOf(
    403 to "Bạn cần ghi danh khóa học, hoàn thành bài tiên quyết và có kỹ năng này được mở để tự luyện.",
    404 to "Không tìm thấy khóa học hoặc đề tự luyện.",
    409 to "Lượt tự luyện này đã được ghi với nội dung khác.")

/** Backend limit for one self-practice record. */
const val MAX_SELF_PRACTICE_SECONDS = 86_400

class DefaultPracticeRepository(private val api: PracticeApi, private val session: SessionManager) : PracticeRepository {

    override suspend fun listWritingPrompts(courseId: String, limit: Int?, cursor: String?) = apiCall(*selfPracticeErrors) {
        session.authorized { api.listWritingPrompts(it, courseId.trim(), limit, cursor).mapData { page -> page.toPromptPage(SelfPracticeSkill.WRITING) } }
    }

    override suspend fun listSpeakingPrompts(courseId: String, limit: Int?, cursor: String?) = apiCall(*selfPracticeErrors) {
        session.authorized { api.listSpeakingPrompts(it, courseId.trim(), limit, cursor).mapData { page -> page.toPromptPage(SelfPracticeSkill.SPEAKING) } }
    }

    override suspend fun recordSelfPractice(command: RecordSelfPracticeCommand) = sendSelfPractice(command.toRequest())

    internal suspend fun sendSelfPractice(body: RecordSelfPracticeRequest) = apiCall(*selfPracticeErrors,
        422 to "Thời điểm luyện chưa hợp lệ. Kiểm tra ngày giờ trên thiết bị rồi thử lại.") {
        require(body.durationSeconds in 0..MAX_SELF_PRACTICE_SECONDS) { "durationSeconds must be within 0..$MAX_SELF_PRACTICE_SECONDS" }
        session.authorized { api.recordSelfPractice(it, body).mapData { dto ->
            Receipt(dto.id.requireField("id"), dto.status.requireField("status"))
        } }
    }

    override suspend fun startPracticeSession(lessonId: String, contentVersion: Int, clientRequestId: String) = apiCall(*practiceErrors) {
        session.authorized { api.startPracticeSession(it, StartPracticeCommand(lessonId.trim(), contentVersion, clientRequestId).toRequest()).mapData { dto -> dto.toDomain() } }
    }
    override suspend fun getPracticeSession(sessionId: String) = apiCall(*practiceErrors) {
        session.authorized { api.getPracticeSession(it, sessionId.trim()).mapData { dto -> dto.toDomain() } }
    }
    override suspend fun abandonPracticeSession(sessionId: String) = apiCall(*practiceErrors) {
        session.authorized { api.abandonPracticeSession(it, sessionId.trim()).mapData { dto -> dto.toDomain() } }
    }
}
