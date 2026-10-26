package com.example.languagelearning.data.progress

import com.example.languagelearning.core.network.apiCall
import com.example.languagelearning.core.network.mapData
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.repository.ProgressRepository

class DefaultProgressRepository(private val api: ProgressApi, private val session: SessionManager) : ProgressRepository {

    override suspend fun getCourseProgress(courseId: String): com.example.languagelearning.domain.model.CourseProgress =
        com.example.languagelearning.data.pendingIntegration("/api/v2/progress/courses/:courseId")

    override suspend fun getLessonProgress(lessonId: String): com.example.languagelearning.domain.model.LessonProgress =
        com.example.languagelearning.data.pendingIntegration("/api/v2/progress/lessons/:lessonId")

    override suspend fun startStudySession(command: com.example.languagelearning.domain.model.StartStudySessionCommand): com.example.languagelearning.domain.model.StudySession =
        com.example.languagelearning.data.pendingIntegration("/api/v2/progress/study-sessions")

    override suspend fun heartbeatStudySession(sessionId: String, command: com.example.languagelearning.domain.model.HeartbeatStudySessionCommand): com.example.languagelearning.domain.model.StudySession =
        com.example.languagelearning.data.pendingIntegration("/api/v2/progress/study-sessions/:sessionId/heartbeat")

    override suspend fun endStudySession(sessionId: String): com.example.languagelearning.domain.model.StudySession =
        com.example.languagelearning.data.pendingIntegration("/api/v2/progress/study-sessions/:sessionId/end")

    override suspend fun stats(monthly: Boolean, from: String, timezone: String) = apiCall {
        session.authorized { bearer ->
            (if (monthly) api.getMonthlyStats(bearer, from = from, timezone = timezone) else api.getWeeklyStats(bearer, from = from, timezone = timezone)).mapData { dto -> dto.toDomain() }
        }
    }
}
