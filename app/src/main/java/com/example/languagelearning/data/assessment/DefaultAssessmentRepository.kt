package com.example.languagelearning.data.assessment

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.AssessmentRepository

private const val ASSESSMENT_LOCKED = "Bạn cần ghi danh khóa học và có chức năng Kiểm tra được mở."

/** Lists and starting attempts are integrated (FE-19); answering, results and reviewer tools follow in FE-20/21. */
class DefaultAssessmentRepository(
    private val api: AssessmentApi,
    private val session: SessionManager,
) : AssessmentRepository {
    override suspend fun listAssignments() = apiCall {
        session.authorized { api.listAssignments(it).mapData { list -> list.mapRequired { dto -> dto.toDomain() } } }
    }

    override suspend fun listAssessments(courseId: String) = collectPages { cursor ->
        apiCall(403 to ASSESSMENT_LOCKED, 404 to "Không tìm thấy khóa học đã phát hành.") {
            session.authorized { api.listAssessments(it, courseId.trim(), cursor = cursor).mapData { page ->
                Page(page.items.requireField("items").mapRequired { dto -> dto.toDomain() }, page.nextCursor)
            } }
        }
    }

    override suspend fun getAssessment(assessmentId: String) = apiCall(403 to ASSESSMENT_LOCKED, 404 to "Bài kiểm tra không còn được phát hành.") {
        session.authorized { api.getAssessment(it, assessmentId.trim()).mapData { dto -> dto.toDomain() } }
    }

    // 409 covers: already attempted, previous attempt timed out, not open yet, past due, unpublished.
    override suspend fun startAttempt(assignmentId: String, command: StartAttemptCommand) = apiCall(403 to ASSESSMENT_LOCKED,
        404 to "Không tìm thấy bài được giao.", 409 to "Chưa thể bắt đầu: bài chưa mở, đã quá hạn hoặc bạn đã làm bài này.") {
        session.authorized { api.startAttempt(it, assignmentId.trim(), command.toRequest()).mapData { dto -> dto.toDomain() } }
    }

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
