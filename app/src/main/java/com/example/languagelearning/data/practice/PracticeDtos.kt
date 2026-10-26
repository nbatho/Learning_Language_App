package com.example.languagelearning.data.practice

/** Response shape from the backend contract. */
data class PracticePromptDto(
    val id: String? = null,
    val lessonId: String? = null,
    val skill: String? = null,
    val prompt: String? = null,
    val guidance: String? = null,
)

/** Response shape from the backend contract. */
data class PracticeSessionDto(
    val id: String? = null,
    val lessonId: String? = null,
    val contentVersion: Int? = null,
    val status: String? = null,
    val exerciseIds: List<String?>? = null,
    val answeredExerciseIds: List<String?>? = null,
    val correctCount: Int? = null,
    val totalCount: Int? = null,
)

/** Request shape from the backend contract. */
data class RecordSelfPracticeRequest(
    val promptId: String,
    val skill: String,
    val practicedAt: String,
    val durationSeconds: Int,
    val clientRequestId: String,
)

/** Request shape from the backend contract. */
data class StartPracticeRequest(
    val lessonId: String,
    val contentVersion: Int,
    val clientRequestId: String,
)
