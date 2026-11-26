package com.example.languagelearning.data.assessment

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.AssessmentRepository

/** Registered in AppContainer; methods throw API_NOT_INTEGRATED until the feature is integrated. */
class DefaultAssessmentRepository(
    private val api: AssessmentApi,
    private val session: SessionManager,
) : AssessmentRepository {
    override suspend fun listAssignments(): List<Assignment> =
        pendingIntegration("/api/v2/assessments/assignments/me")

    override suspend fun listAssessments(courseId: String, limit: Int?, cursor: String?): List<Assessment> =
        pendingIntegration("/api/v2/assessments")

    override suspend fun getAssessment(assessmentId: String): Assessment =
        pendingIntegration("/api/v2/assessments/:assessmentId")

    override suspend fun startAttempt(assignmentId: String, command: StartAttemptCommand): AssessmentAttempt =
        pendingIntegration("/api/v2/assessments/assignments/:assignmentId/attempts")

    override suspend fun saveResponse(attemptId: String, itemId: String, command: SaveResponseCommand): AssessmentResponseSaved =
        pendingIntegration("/api/v2/assessments/attempts/:attemptId/responses/:itemId")

    override suspend fun submitAttempt(attemptId: String, command: SubmitAttemptCommand): AssessmentAttempt =
        pendingIntegration("/api/v2/assessments/attempts/:attemptId/submit")

    override suspend fun getResult(attemptId: String): AssessmentResult =
        pendingIntegration("/api/v2/assessments/attempts/:attemptId/result")

    override suspend fun assignReviewer(attemptId: String, command: AssignReviewerCommand): Unit =
        pendingIntegration("/api/v2/assessments/attempts/:attemptId/reviewer")

    override suspend fun submitRubricScore(attemptId: String, command: SubmitRubricScoreCommand): AssessmentResult =
        pendingIntegration("/api/v2/assessments/attempts/:attemptId/rubric")

    override suspend fun requestReview(attemptId: String, command: RequestReviewCommand): com.example.languagelearning.domain.model.Receipt =
        pendingIntegration("/api/v2/assessments/attempts/:attemptId/review-requests")
}
