package com.example.languagelearning.domain.model

data class CreateAttemptCommand(
    val taskId: String,
    val mediaId: String,
    val clientRequestId: String,
)

/** Lifecycle on the backend: pending → processing → completed | failed. The app never computes a score itself. */
data class PronunciationAttempt(
    val id: String,
    val taskId: String,
    val mediaId: String,
    val status: String,
    val transcript: String?,
    val score: Double?,
    val metrics: PronunciationMetrics?,
    val wordFeedback: List<WordFeedback>?,
    val errorCode: String?,
    val createdAt: String,
    val completedAt: String?,
) {
    val finished: Boolean get() = status == "completed" || status == "failed"
}

/** 0–100 each; [overall] equals the attempt score. */
data class PronunciationMetrics(val overall: Double, val accuracy: Double, val fluency: Double, val completeness: Double)

/** errorType: none | mispronunciation | omission | insertion. */
data class WordFeedback(val word: String, val accuracy: Double, val errorType: String)

data class PronunciationAttemptPage(val attempts: List<PronunciationAttempt>, val nextCursor: String?)

/** A sentence to read aloud, with its reference recording. */
data class PronunciationTask(
    val id: String,
    val exerciseId: String,
    val lessonId: String,
    val courseId: String,
    val languageCode: String,
    val referenceText: String,
    val sampleAudioUrl: String,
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
