package com.example.languagelearning.data.pronunciation


data class CreateAttemptRequest(
    val taskId: String,
    val mediaId: String,
    val clientRequestId: String,
)


/** [purpose] defaults to pronunciation on the backend (30 s max); assessment allows up to 300000 ms. */
data class CreateMediaRequest(
    val contentType: String,
    val sizeBytes: Long,
    val durationMs: Int,
    val consent: Boolean,
    val clientRequestId: String,
    val purpose: String? = null,
)


data class PronunciationAttemptDto(
    val id: String? = null,
    val taskId: String? = null,
    val mediaId: String? = null,
    val status: String? = null,
    val transcript: String? = null,
    val score: Double? = null,
    val metrics: PronunciationMetricsDto? = null,
    val wordFeedback: List<WordFeedbackDto?>? = null,
    val errorCode: String? = null,
    val createdAt: String? = null,
    val completedAt: String? = null,
)


/** uploadUrl is presigned: PUT the file without the Bearer token. */
data class PronunciationMediaDto(
    val id: String? = null,
    val purpose: String? = null,
    val status: String? = null,
    val contentType: String? = null,
    val sizeBytes: Long? = null,
    val durationMs: Int? = null,
    val uploadUrl: String? = null,
    val expiresAt: String? = null,
)


data class PronunciationMetricsDto(
    val overall: Double? = null,
    val accuracy: Double? = null,
    val fluency: Double? = null,
    val completeness: Double? = null,
)


data class PronunciationTaskDto(
    val id: String? = null,
    val exerciseId: String? = null,
    val lessonId: String? = null,
    val courseId: String? = null,
    val languageCode: String? = null,
    val referenceText: String? = null,
    val sampleAudioUrl: String? = null,
)


data class WordFeedbackDto(
    val word: String? = null,
    val accuracy: Double? = null,
    val errorType: String? = null,
)
