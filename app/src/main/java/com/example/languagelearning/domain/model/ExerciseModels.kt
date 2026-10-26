package com.example.languagelearning.domain.model

data class AnswerResult(val answerId: String, val sessionId: String, val exerciseId: String,
    val correct: Boolean, val completedSentence: String?, val explanation: String?,
    val answeredCount: Int, val totalCount: Int, val sessionStatus: String)

data class AnswerSubmission(val sessionId: String, val contentVersion: Int, val answer: ExerciseAnswer,
    val clientRequestId: String, val retryOfAnswerId: String? = null)

data class Exercise(val id: String, val lessonId: String, val type: String, val skill: String,
    val prompt: String, val options: List<ExerciseOption>?, val guidance: String?)

data class ExerciseAnswer(val exerciseId: String, val type: String, val optionIds: List<String>)

data class ExerciseDraft(val lessonId: String, val contentVersion: Int, val startRequestId: String,
    val sessionId: String? = null, val currentExerciseId: String? = null,
    val selectedIds: List<String> = emptyList(), val feedback: AnswerResult? = null,
    val pending: AnswerSubmission? = null, val retryOfAnswerId: String? = null)

data class ExerciseOption(val id: String, val text: String, val pinyin: String?)

data class LessonAttempt(val id: String, val lessonId: String, val correctItems: Int,
    val totalItems: Int, val score: Double, val submittedAt: String)

data class LessonSubmissionResult(val attemptId: String, val correctItems: Int,
    val totalItems: Int, val score: Double, val completedAt: String)

data class SubmitExerciseAnswerCommand(
    val sessionId: String,
    val contentVersion: Int,
    val value: com.example.languagelearning.domain.model.AnswerValue,
    val clientRequestId: String,
    val retryOfAnswerId: String? = null,
)

data class SubmitLessonCommand(
    val contentVersion: Int,
    val clientRequestId: String,
    val answers: List<SubmittedExercise>,
)

data class SubmittedExercise(
    val exerciseId: String,
    val value: com.example.languagelearning.domain.model.AnswerValue,
)
