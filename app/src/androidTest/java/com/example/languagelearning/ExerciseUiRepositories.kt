package com.example.languagelearning

import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*
import java.io.IOException

internal class MemoryExerciseDrafts : ExerciseDraftStore {
    private val values = mutableMapOf<Pair<String, String>, ExerciseDraft>()
    override fun useAccount(userId: String?) = Unit
    override suspend fun read(userId: String, lessonId: String) = values[userId to lessonId]
    override suspend fun write(userId: String, draft: ExerciseDraft) { values[userId to draft.lessonId] = draft }
    override suspend fun remove(userId: String, lessonId: String) { values.remove(userId to lessonId) }
}

/** Controlled server fixture: answer keys exist only in tests. */
internal class ExerciseUiRepositories : ExerciseRepository, PracticeRepository {

    override suspend fun listWritingPrompts(courseId: String, limit: Int?, cursor: String?): List<com.example.languagelearning.domain.model.PracticePrompt> =
        com.example.languagelearning.data.pendingIntegration("test:listWritingPrompts")

    override suspend fun listSpeakingPrompts(courseId: String, limit: Int?, cursor: String?): List<com.example.languagelearning.domain.model.PracticePrompt> =
        com.example.languagelearning.data.pendingIntegration("test:listSpeakingPrompts")

    override suspend fun recordSelfPractice(command: com.example.languagelearning.domain.model.RecordSelfPracticeCommand): com.example.languagelearning.domain.model.Receipt =
        com.example.languagelearning.data.pendingIntegration("test:recordSelfPractice")

    val firstId = "66666666-6666-4666-8666-666666666666"
    val secondId = "77777777-7777-4777-8777-777777777777"
    var session: PracticeSession? = null
    val submissions = mutableListOf<AnswerSubmission>()
    private val receipts = mutableMapOf<String, AnswerResult>()
    private val firstAnswers = mutableMapOf<String, AnswerResult>()
    var loseFirstResponse = false
    var unsupported = false
    private fun questions(lessonId: String) = listOf(
        Exercise(firstId, lessonId, if (unsupported) "other" else "multiple_choice", "reading", "Chọn lời chào phù hợp", listOf(
            ExerciseOption("a", "再见", "zài jiàn"), ExerciseOption("b", "你好", "nǐ hǎo")), "Chọn một phương án."),
        Exercise(secondId, lessonId, "ordering", "writing", "Sắp xếp lời giới thiệu", listOf(
            ExerciseOption("t2", "学习", "xué xí"), ExerciseOption("t1", "我", "wǒ")), null))
    override suspend fun listLessonExercises(lessonId: String) = questions(lessonId)
    override suspend fun getExercise(exerciseId: String) = questions(requireNotNull(session).lessonId).single { it.id == exerciseId }
    override suspend fun startPracticeSession(lessonId: String, contentVersion: Int, clientRequestId: String): PracticeSession {
        val existing = session
        if (existing?.status == "in_progress") return existing
        firstAnswers.clear(); receipts.clear()
        return PracticeSession("88888888-8888-4888-8888-888888888888", lessonId, contentVersion, "in_progress",
            listOf(firstId, secondId), emptyList(), 0, 2).also { session = it }
    }
    override suspend fun getPracticeSession(sessionId: String) = requireNotNull(session)
    override suspend fun abandonPracticeSession(sessionId: String) = requireNotNull(session).copy(status = "abandoned").also { session = it }
    override suspend fun submitAnswer(submission: AnswerSubmission): AnswerResult {
        submissions += submission
        receipts[submission.clientRequestId]?.let { return it }
        val correct = if (submission.answer.type == "multiple_choice") submission.answer.optionIds == listOf("b")
            else submission.answer.optionIds == listOf("t1", "t2")
        val first = submission.retryOfAnswerId == null
        val count = firstAnswers.size + if (first && submission.answer.exerciseId !in firstAnswers) 1 else 0
        val result = AnswerResult("answer-${submissions.size}", submission.sessionId, submission.answer.exerciseId, correct,
            if (submission.answer.type == "ordering") "我学习" else "你好", "Giải thích từ API.", count, 2,
            if (count == 2) "completed" else "in_progress")
        if (first) firstAnswers[submission.answer.exerciseId] = result
        receipts[submission.clientRequestId] = result
        session = requireNotNull(session).copy(status = result.sessionStatus, answeredExerciseIds = firstAnswers.keys.toList(),
            correctCount = firstAnswers.values.count { it.correct })
        if (loseFirstResponse) { loseFirstResponse = false; throw IOException("Response lost") }
        return result
    }
    override suspend fun submitLessonAttempt(lessonId: String, contentVersion: Int, clientRequestId: String,
        answers: List<ExerciseAnswer>): LessonSubmissionResult = error("Mobile flow must not submit a duplicate batch attempt")
    override suspend fun getAttempt(attemptId: String): LessonAttempt = error("Not used by the mobile session flow")
}
