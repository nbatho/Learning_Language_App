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

/** What a recording is for; the backend allows 30 s for pronunciation and 5 min for assessment answers. */
enum class MediaPurpose(val code: String) { PRONUNCIATION("pronunciation"), ASSESSMENT("assessment") }

data class CreateMediaCommand(
    val contentType: String,
    val sizeBytes: Long,
    val durationMs: Int,
    val purpose: MediaPurpose,
    val clientRequestId: String,
)

/** A recording slot on the backend; [uploadUrl] is a fresh signed PUT URL while the media is pending. */
data class PronunciationMedia(
    val id: String,
    val purpose: String,
    val status: String,
    val contentType: String,
    val sizeBytes: Long,
    val durationMs: Int,
    val uploadUrl: String?,
    val expiresAt: String,
) {
    val ready: Boolean get() = status == "ready"
    /** Size or type did not match; the file was deleted and a new media is needed. */
    val rejected: Boolean get() = status == "rejected" || status == "deleted"
}
