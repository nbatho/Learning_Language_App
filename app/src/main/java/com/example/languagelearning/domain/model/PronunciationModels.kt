package com.example.languagelearning.domain.model

data class CreateAttemptCommand(
    val taskId: String,
    val mediaId: String,
    val clientRequestId: String,
)

data class PronunciationAttempt(
    val id: String,
    val taskId: String,
    val status: String,
    val feedback: String? = null,
    val score: Double? = null,
)

data class PronunciationTask(
    val id: String,
    val lessonId: String,
    val text: String,
    val audioUrl: String? = null,
)
