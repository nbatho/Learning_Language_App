package com.example.languagelearning.data.pronunciation

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PronunciationRepository

/** Registered in AppContainer; methods throw API_NOT_INTEGRATED until the feature is integrated. */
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
}
