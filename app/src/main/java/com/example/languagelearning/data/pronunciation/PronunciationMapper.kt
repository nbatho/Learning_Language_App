package com.example.languagelearning.data.pronunciation

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*

fun CreateAttemptCommand.toRequest(): CreateAttemptRequest = CreateAttemptRequest(taskId = taskId, mediaId = mediaId, clientRequestId = clientRequestId)

fun PronunciationAttemptDto.toDomain(): PronunciationAttempt = PronunciationAttempt(
    id = id.requireField("PronunciationAttempt.id"),
    taskId = taskId.requireField("PronunciationAttempt.taskId"),
    mediaId = mediaId.requireField("PronunciationAttempt.mediaId"),
    status = status.requireField("PronunciationAttempt.status"),
    transcript = transcript,
    score = score,
    metrics = metrics?.let { m -> PronunciationMetrics(
        m.overall.requireField("metrics.overall"), m.accuracy.requireField("metrics.accuracy"),
        m.fluency.requireField("metrics.fluency"), m.completeness.requireField("metrics.completeness")) },
    wordFeedback = wordFeedback?.mapRequired { w -> WordFeedback(w.word.requireField("wordFeedback.word"),
        w.accuracy.requireField("wordFeedback.accuracy"), w.errorType.requireField("wordFeedback.errorType")) },
    errorCode = errorCode,
    createdAt = createdAt.requireField("PronunciationAttempt.createdAt").requireInstant("PronunciationAttempt.createdAt"),
    completedAt = completedAt,
).also { attempt ->
    // A completed attempt without a score, or a failed one without a reason, cannot be shown honestly.
    if (attempt.status == "completed" && (attempt.score == null || attempt.metrics == null)) throw invalidResponse("PronunciationAttempt.score")
    if (attempt.status == "failed" && attempt.errorCode == null) throw invalidResponse("PronunciationAttempt.errorCode")
}

fun PronunciationTaskDto.toDomain(): PronunciationTask = PronunciationTask(
    id = id.requireField("PronunciationTask.id"),
    exerciseId = exerciseId.requireField("PronunciationTask.exerciseId"),
    lessonId = lessonId.requireField("PronunciationTask.lessonId"),
    courseId = courseId.requireField("PronunciationTask.courseId"),
    languageCode = languageCode.requireField("PronunciationTask.languageCode"),
    referenceText = referenceText.requireField("PronunciationTask.referenceText"),
    sampleAudioUrl = sampleAudioUrl.requireField("PronunciationTask.sampleAudioUrl"),
)

fun CreateMediaCommand.toRequest(): CreateMediaRequest = CreateMediaRequest(contentType = contentType, sizeBytes = sizeBytes,
    durationMs = durationMs, consent = true, clientRequestId = clientRequestId, purpose = purpose.code)

fun PronunciationMediaDto.toDomain(): PronunciationMedia = PronunciationMedia(
    id = id.requireField("PronunciationMedia.id"),
    purpose = purpose.requireField("PronunciationMedia.purpose"),
    status = status.requireField("PronunciationMedia.status"),
    contentType = contentType.requireField("PronunciationMedia.contentType"),
    sizeBytes = sizeBytes.requireField("PronunciationMedia.sizeBytes"),
    durationMs = durationMs.requireField("PronunciationMedia.durationMs"),
    uploadUrl = uploadUrl,
    expiresAt = expiresAt.requireField("PronunciationMedia.expiresAt").requireInstant("PronunciationMedia.expiresAt"),
)
