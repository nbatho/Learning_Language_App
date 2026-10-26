package com.example.languagelearning.data.pronunciation


data class CreateAttemptRequest(
    val taskId: String,
    val mediaId: String,
    val clientRequestId: String,
)


data class PronunciationAttemptDto(
    val id: String? = null,
    val taskId: String? = null,
    val status: String? = null,
    val feedback: String? = null,
    val score: Double? = null,
)


data class PronunciationTaskDto(
    val id: String? = null,
    val lessonId: String? = null,
    val text: String? = null,
    val audioUrl: String? = null,
)
