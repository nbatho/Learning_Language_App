package com.example.languagelearning.data.pronunciation

/** Request shape from the backend contract. */
data class CreateAttemptRequest(
    val taskId: String,
    val mediaId: String,
    val clientRequestId: String,
)

/** Response shape from the backend contract. */
data class PronunciationAttemptDto(
    val id: String? = null,
    val taskId: String? = null,
    val status: String? = null,
    val feedback: String? = null,
    val score: Double? = null,
)

/** Response shape from the backend contract. */
data class PronunciationTaskDto(
    val id: String? = null,
    val lessonId: String? = null,
    val text: String? = null,
    val audioUrl: String? = null,
)
