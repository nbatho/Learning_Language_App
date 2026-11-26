package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.MediaPurpose
import kotlinx.coroutines.flow.Flow

/** Why an upload stopped for good; anything else is retried in the background. */
enum class MediaUploadFailure {
    /** The backend found a size or type mismatch; record or upload again. */
    REJECTED,
    /** Media expire 24 h after creation. */
    EXPIRED,
    /** The recording was deleted from the device (local data cleared, account removed). */
    FILE_MISSING,
    /** Another account signed in, or nobody is signed in. */
    SIGNED_OUT,
    /** The backend refused the request (validation, permission); retrying the same request cannot succeed. */
    REFUSED,
}

sealed interface MediaUploadStatus {
    /** Waiting for the network or retrying after a temporary failure (offline, 429, 503, file not yet visible). */
    data object Pending : MediaUploadStatus
    data class Ready(val mediaId: String) : MediaUploadStatus
    data class Failed(val reason: MediaUploadFailure) : MediaUploadStatus
}

/**
 * Background upload of a recording: create media → PUT the file to the signed URL → complete. It
 * survives the app being closed. The returned upload ID is also the request's clientRequestId.
 */
interface MediaUploadQueue {
    fun enqueue(userId: String, filePath: String, durationMs: Long, purpose: MediaPurpose): String
    fun status(uploadId: String): Flow<MediaUploadStatus>
    fun cancel(uploadId: String)
}
