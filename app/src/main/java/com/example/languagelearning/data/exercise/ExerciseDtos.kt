package com.example.languagelearning.data.exercise

/** Response shape from the backend contract. */
data class AnswerResultDto(
    val answerId: String? = null,
    val sessionId: String? = null,
    val exerciseId: String? = null,
    val correct: Boolean? = null,
    val completedSentence: String? = null,
    val explanation: String? = null,
    val answeredCount: Int? = null,
    val totalCount: Int? = null,
    val sessionStatus: String? = null,
)

/** Response shape from the backend contract. */
data class ExerciseDto(
    val id: String? = null,
    val lessonId: String? = null,
    val type: String? = null,
    val skill: String? = null,
    val prompt: String? = null,
    val options: List<ExerciseOptionDto?>? = null,
    val guidance: String? = null,
)

/** Response shape from the backend contract. */
data class ExerciseOptionDto(
    val id: String? = null,
    val text: String? = null,
    val pinyin: String? = null,
)

/** Response shape from the backend contract. */
data class LessonAttemptDto(
    val id: String? = null,
    val lessonId: String? = null,
    val correctItems: Int? = null,
    val totalItems: Int? = null,
    val score: Double? = null,
    val submittedAt: String? = null,
)

/** Response shape from the backend contract. */
data class LessonSubmissionResultDto(
    val attemptId: String? = null,
    val correctItems: Int? = null,
    val totalItems: Int? = null,
    val score: Double? = null,
    val completedAt: String? = null,
)

/** Request shape from the backend contract. */
data class SubmitAnswerRequest(
    val sessionId: String,
    val contentVersion: Int,
    val value: com.google.gson.JsonElement,
    val clientRequestId: String,
    val retryOfAnswerId: String? = null,
)

/** Request shape from the backend contract. */
data class SubmitLessonRequest(
    val contentVersion: Int,
    val clientRequestId: String,
    val answers: List<SubmittedExercise?>,
)

/** Request shape from the backend contract. */
data class SubmittedExercise(
    val exerciseId: String,
    val value: com.google.gson.JsonElement,
)
