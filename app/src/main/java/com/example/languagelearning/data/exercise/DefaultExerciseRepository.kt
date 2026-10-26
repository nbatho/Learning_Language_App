package com.example.languagelearning.data.exercise

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.ExerciseRepository
import com.google.gson.*

private val exerciseErrors = arrayOf(
    403 to "Bạn cần ghi danh, hoàn thành bài tiên quyết hoặc chờ kỹ năng được mở để làm bài tập.",
    404 to "Không tìm thấy bài tập, phiên luyện hoặc lượt làm bài của bạn.",
    409 to "Phiên, đáp án hoặc phiên bản bài học đã thay đổi. Hãy đồng bộ lại phiên trước khi tiếp tục.",
    422 to "Đáp án chưa hợp lệ hoặc bài học chưa có bài tập khách quan phù hợp.")

class DefaultExerciseRepository(private val api: ExerciseApi, private val session: SessionManager) : ExerciseRepository {
    override suspend fun listLessonExercises(lessonId: String) = apiCall(*exerciseErrors) {
        session.authorized { api.listLessonExercises(it, lessonId.trim()).mapData { list -> list.mapRequired { dto -> dto.toDomain() } } }
    }
    override suspend fun getExercise(exerciseId: String) = apiCall(*exerciseErrors) {
        session.authorized { api.getExercise(it, exerciseId.trim()).mapData { dto -> dto.toDomain() } }
    }
    override suspend fun submitAnswer(submission: AnswerSubmission) = apiCall(*exerciseErrors) {
        val body = submission.toRequest()
        session.authorized { api.submitAnswer(it, submission.answer.exerciseId, body).mapData { dto -> dto.toDomain() } }
    }
    override suspend fun submitLessonAttempt(lessonId: String, contentVersion: Int,
        clientRequestId: String, answers: List<ExerciseAnswer>) = apiCall(*exerciseErrors) {
        val body = SubmitLessonRequest(contentVersion, clientRequestId, answers.map { it.toSubmittedExercise() })
        session.authorized { api.submitLessonAttempt(it, lessonId.trim(), body).mapData { dto -> dto.toDomain() } }
    }
    override suspend fun getAttempt(attemptId: String) = apiCall(*exerciseErrors) {
        session.authorized { api.getAttempt(it, attemptId.trim()).mapData { dto -> dto.toDomain() } }
    }
}
