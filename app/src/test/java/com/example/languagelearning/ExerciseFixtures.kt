package com.example.languagelearning

import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred

internal class TestExerciseDrafts : ExerciseDraftStore {
    val values = mutableMapOf<Pair<String, String>, ExerciseDraft>()
    var rejectPending = false
    override fun useAccount(userId: String?) = Unit
    override suspend fun read(userId: String, lessonId: String) = values[userId to lessonId]
    override suspend fun write(userId: String, draft: ExerciseDraft) {
        if (rejectPending && draft.pending != null) throw IOException("Disk full")
        values[userId to draft.lessonId] = draft
    }
    override suspend fun remove(userId: String, lessonId: String) { values.remove(userId to lessonId) }
}

internal class TestExerciseServer : ExerciseRepository, PracticeRepository, LessonRepository {

    override suspend fun listWritingPrompts(courseId: String, limit: Int?, cursor: String?): List<com.example.languagelearning.domain.model.PracticePrompt> =
        com.example.languagelearning.data.pendingIntegration("test:listWritingPrompts")

    override suspend fun listSpeakingPrompts(courseId: String, limit: Int?, cursor: String?): List<com.example.languagelearning.domain.model.PracticePrompt> =
        com.example.languagelearning.data.pendingIntegration("test:listSpeakingPrompts")

    override suspend fun recordSelfPractice(command: com.example.languagelearning.domain.model.RecordSelfPracticeCommand): com.example.languagelearning.domain.model.Receipt =
        com.example.languagelearning.data.pendingIntegration("test:recordSelfPractice")

    override suspend fun publishLesson(lessonId: String, command: com.example.languagelearning.domain.model.PublishLessonCommand): com.example.languagelearning.domain.model.Lesson =
        com.example.languagelearning.data.pendingIntegration("test:publishLesson")

    var lesson = Lesson("lesson", "course", "unit", "Bài học", 1, "published", null)
    var questions = listOf(
        Exercise("e1", "lesson", "multiple_choice", "reading", "Chọn", listOf(ExerciseOption("a", "一样", null), ExerciseOption("b", "一样", null)), null),
        Exercise("e2", "lesson", "ordering", "writing", "Sắp xếp", listOf(ExerciseOption("t2", "学", null), ExerciseOption("t1", "我", null)), null))
    var session: PracticeSession? = null
    var starts = 0
    var abandonCalls = 0
    var loseResponse = false
    var failSessionRead = false
    var failAbandon = false
    var lessonError: Exception? = null
    var submitError: Exception? = null
    var waitForQuestion: CompletableDeferred<Unit>? = null
    val submissions = mutableListOf<AnswerSubmission>()
    private val receipts = mutableMapOf<String, AnswerResult>()
    private val first = mutableMapOf<String, AnswerResult>()
    override suspend fun listLessons(courseId: String, unitId: String?) = listOf(lesson)
    override suspend fun getLesson(lessonId: String): Lesson {
        lessonError?.let { throw it }
        return lesson
    }
    override suspend fun getLessonProgress(lessonId: String) = LessonProgress(lessonId, null, 0, null, "not_started")
    override suspend fun listLessonExercises(lessonId: String) = questions
    override suspend fun getExercise(exerciseId: String): Exercise {
        waitForQuestion?.await()
        return questions.single { it.id == exerciseId }
    }
    override suspend fun startPracticeSession(lessonId: String, contentVersion: Int, clientRequestId: String): PracticeSession {
        starts++
        session?.takeIf { it.status == "in_progress" }?.let { return it }
        receipts.clear(); first.clear()
        return PracticeSession("session-$starts", lessonId, contentVersion, "in_progress", questions.map { it.id }, emptyList(), 0, questions.size).also { session = it }
    }
    override suspend fun getPracticeSession(sessionId: String): PracticeSession {
        if (failSessionRead) throw IOException()
        return requireNotNull(session)
    }
    override suspend fun abandonPracticeSession(sessionId: String): PracticeSession {
        abandonCalls++
        if (failAbandon) throw IOException()
        return requireNotNull(session).copy(status = "abandoned").also { session = it }
    }
    override suspend fun submitAnswer(submission: AnswerSubmission): AnswerResult {
        submitError?.let { throw it }
        submissions += submission
        receipts[submission.clientRequestId]?.let { return it }
        val correct = if (submission.answer.type == "multiple_choice") submission.answer.optionIds == listOf("b") else submission.answer.optionIds == listOf("t1", "t2")
        val count = first.size + if (submission.retryOfAnswerId == null && submission.answer.exerciseId !in first) 1 else 0
        val result = AnswerResult("answer-${submissions.size}", submission.sessionId, submission.answer.exerciseId, correct, null, null,
            count, questions.size, if (count == questions.size) "completed" else "in_progress")
        if (submission.retryOfAnswerId == null) first[submission.answer.exerciseId] = result
        receipts[submission.clientRequestId] = result
        session = requireNotNull(session).copy(status = result.sessionStatus, answeredExerciseIds = first.keys.toList(), correctCount = first.values.count { it.correct })
        if (loseResponse) { loseResponse = false; throw IOException() }
        return result
    }
    override suspend fun submitLessonAttempt(lessonId: String, contentVersion: Int, clientRequestId: String,
        answers: List<ExerciseAnswer>): LessonSubmissionResult = error("Never double-count mobile sessions as batch attempts")
    override suspend fun getAttempt(attemptId: String): LessonAttempt = error("Not a mobile session")
}
