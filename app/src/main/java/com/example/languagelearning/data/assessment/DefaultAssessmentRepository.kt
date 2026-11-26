package com.example.languagelearning.data.assessment

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.AssessmentRepository

private const val REVIEW_CONFLICT = "Không gửi được: điểm chưa chốt, đã quá 7 ngày kể từ khi có điểm, hoặc đã có một yêu cầu khác đang chờ xử lý."
private const val ASSESSMENT_LOCKED = "Bạn cần ghi danh khóa học và có chức năng Kiểm tra được mở."

/** The learner side of assessments: assignments, attempts (FE-19/20), results and review requests (FE-21). */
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

    // 403/404/409: not the owner, not in progress anymore, or the time is up.
    override suspend fun getAttemptContent(attemptId: String) = apiCall(403 to ASSESSMENT_LOCKED,
        404 to "Không tìm thấy lượt làm bài.", 409 to "Lượt làm bài đã nộp hoặc đã hết giờ.") {
        session.authorized { api.getAttemptContent(it, attemptId.trim()).mapData { dto -> dto.toDomain() } }
    }

    // 409: stale version (answered on another device), time up, submitted, or the recording is not ready.
    override suspend fun saveResponse(attemptId: String, itemId: String, command: SaveResponseCommand) =
        sendResponse(attemptId, itemId, command.toRequest())

    internal suspend fun sendResponse(attemptId: String, itemId: String, body: SaveResponseRequest) = apiCall(403 to ASSESSMENT_LOCKED,
        404 to "Không tìm thấy câu hỏi hoặc bản ghi.", 409 to "Câu trả lời vừa đổi ở nơi khác, đã hết giờ hoặc bản ghi chưa sẵn sàng.",
        422 to "Câu trả lời chưa đúng định dạng của câu hỏi này.") {
        session.authorized { api.saveResponse(it, attemptId.trim(), itemId.trim(), body).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun submitAttempt(attemptId: String, command: SubmitAttemptCommand) = apiCall(403 to ASSESSMENT_LOCKED,
        404 to "Không tìm thấy lượt làm bài.", 409 to "Lượt làm bài đã được nộp hoặc không còn nộp được.") {
        session.authorized { api.submitAttempt(it, attemptId.trim(), command.toRequest()).mapData { dto -> dto.toDomain() } }
    }

    override suspend fun getResult(attemptId: String) = apiCall(403 to ASSESSMENT_LOCKED, 404 to "Không tìm thấy kết quả của lượt làm bài này.") {
        session.authorized { api.getResult(it, attemptId.trim()).mapData { dto -> dto.toDomain() } }
    }

    // 409: the result is not final yet, the review period has ended, or another request is still open.
    override suspend fun requestReview(attemptId: String, command: RequestReviewCommand) = apiCall(403 to ASSESSMENT_LOCKED,
        404 to "Không tìm thấy lượt làm bài.", 409 to REVIEW_CONFLICT, 422 to "Lý do cần từ 1 đến 2000 ký tự.") {
        session.authorized { api.requestReview(it, attemptId.trim(), command.toRequest()).mapData { dto ->
            Receipt(dto.id.requireField("Receipt.id"), dto.status.requireField("Receipt.status"))
        } }
    }
}
