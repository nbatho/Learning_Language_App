package com.example.languagelearning.data.exercise

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.SessionManager
import com.example.languagelearning.data.exercise.remote.*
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
        session.authorized { api.listLessonExercises(it, lessonId.trim()).requireData() }
    }
    override suspend fun getExercise(exerciseId: String) = apiCall(*exerciseErrors) {
        session.authorized { api.getExercise(it, exerciseId.trim()).requireData() }
    }
    override suspend fun submitAnswer(submission: AnswerSubmission) = apiCall(*exerciseErrors) {
        val body = SubmitAnswerRequest(submission.sessionId, submission.contentVersion,
            submission.answer.value(), submission.clientRequestId, submission.retryOfAnswerId)
        session.authorized { api.submitAnswer(it, submission.answer.exerciseId, body).requireData() }
    }
    override suspend fun submitLessonAttempt(lessonId: String, contentVersion: Int,
        clientRequestId: String, answers: List<ExerciseAnswer>) = apiCall(*exerciseErrors) {
        val body = SubmitLessonRequest(contentVersion, clientRequestId, answers.map { SubmittedExercise(it.exerciseId, it.value()) })
        session.authorized { api.submitLessonAttempt(it, lessonId.trim(), body).requireData() }
    }
    override suspend fun getAttempt(attemptId: String) = apiCall(*exerciseErrors) {
        session.authorized { api.getAttempt(it, attemptId.trim()).requireData() }
    }
}

private fun ExerciseAnswer.value(): JsonElement = when (type) {
    "multiple_choice" -> {
        require(optionIds.size == 1)
        JsonPrimitive(optionIds.single())
    }
    "ordering" -> JsonArray().apply { optionIds.forEach { add(it) } }
    else -> throw ApiError("UNSUPPORTED_EXERCISE", "Dạng bài tập này chưa hỗ trợ trong luồng làm bài hiện tại.")
}
