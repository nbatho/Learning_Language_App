package com.example.languagelearning.domain.model

data class Exercise(val id: String, val lessonId: String, val type: String, val skill: String,
    val prompt: String, val options: List<ExerciseOption>?, val guidance: String?)
data class ExerciseOption(val id: String, val text: String, val pinyin: String?)

/** Selection contains stable server IDs, never words or a client-calculated grade. */
data class ExerciseAnswer(val exerciseId: String, val type: String, val optionIds: List<String>)
data class AnswerSubmission(val sessionId: String, val contentVersion: Int, val answer: ExerciseAnswer,
    val clientRequestId: String, val retryOfAnswerId: String? = null)
data class AnswerResult(val answerId: String, val sessionId: String, val exerciseId: String,
    val correct: Boolean, val completedSentence: String?, val explanation: String?,
    val answeredCount: Int, val totalCount: Int, val sessionStatus: String)
data class PracticeSession(val id: String, val lessonId: String, val contentVersion: Int, val status: String,
    val exerciseIds: List<String>, val answeredExerciseIds: List<String>, val correctCount: Int, val totalCount: Int)
data class LessonAttempt(val id: String, val lessonId: String, val correctItems: Int,
    val totalItems: Int, val score: Double, val submittedAt: String)
data class LessonSubmissionResult(val attemptId: String, val correctItems: Int,
    val totalItems: Int, val score: Double, val completedAt: String)

/** Written before sending a mutation, so retries survive a process restart. No tokens are stored. */
data class ExerciseDraft(val lessonId: String, val contentVersion: Int, val startRequestId: String,
    val sessionId: String? = null, val currentExerciseId: String? = null,
    val selectedIds: List<String> = emptyList(), val feedback: AnswerResult? = null,
    val pending: AnswerSubmission? = null, val retryOfAnswerId: String? = null)
