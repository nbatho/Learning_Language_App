package com.example.languagelearning.data.progress

import com.example.languagelearning.core.network.apiCall
import com.example.languagelearning.core.network.mapData
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.HeartbeatStudySessionCommand
import com.example.languagelearning.domain.model.StartStudySessionCommand
import com.example.languagelearning.domain.repository.ProgressRepository

private val studySessionErrors = arrayOf(
    403 to "Ghi danh khóa học để ghi nhận thời gian học.",
    404 to "Không tìm thấy khóa học hoặc phiên học.",
    409 to "Phiên học đã kết thúc hoặc yêu cầu đã dùng cho phiên khác. Hãy mở phiên mới.")

class DefaultProgressRepository(private val api: ProgressApi, private val session: SessionManager) : ProgressRepository {

    override suspend fun getCourseProgress(courseId: String): com.example.languagelearning.domain.model.CourseProgress =
        com.example.languagelearning.data.pendingIntegration("/api/v2/progress/courses/:courseId")

    override suspend fun startStudySession(command: StartStudySessionCommand) = apiCall(*studySessionErrors) {
        session.authorized { api.startStudySession(it, command.copy(courseId = command.courseId.trim()).toRequest()).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun heartbeatStudySession(sessionId: String, command: HeartbeatStudySessionCommand) = apiCall(*studySessionErrors) {
        require(command.activeSeconds in 0..MAX_HEARTBEAT_SECONDS) { "activeSeconds must be within 0..$MAX_HEARTBEAT_SECONDS" }
        session.authorized { api.heartbeatStudySession(it, sessionId.trim(), command.toRequest()).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun endStudySession(sessionId: String) = apiCall(*studySessionErrors) {
        session.authorized { api.endStudySession(it, sessionId.trim()).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun stats(monthly: Boolean, from: String, timezone: String) = apiCall {
        session.authorized { bearer ->
            (if (monthly) api.getMonthlyStats(bearer, from = from, timezone = timezone) else api.getWeeklyStats(bearer, from = from, timezone = timezone)).mapData { dto -> dto.toDomain() }
        }
    }

    private companion object { const val MAX_HEARTBEAT_SECONDS = 120 }
}
