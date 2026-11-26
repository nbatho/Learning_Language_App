package com.example.languagelearning.data.pronunciation

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun CreateAttemptCommand.toRequest(): CreateAttemptRequest = pendingIntegration("mapper:pronunciation.CreateAttemptCommand")

fun PronunciationAttemptDto.toDomain(): PronunciationAttempt = pendingIntegration("mapper:pronunciation.PronunciationAttempt")

fun PronunciationTaskDto.toDomain(): PronunciationTask = pendingIntegration("mapper:pronunciation.PronunciationTask")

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
