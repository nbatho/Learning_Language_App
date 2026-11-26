package com.example.languagelearning.data.pronunciation

import com.example.languagelearning.core.audio.WavFormat
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.error.errorKind
import com.example.languagelearning.domain.model.CreateMediaCommand
import com.example.languagelearning.domain.model.MediaPurpose
import com.example.languagelearning.domain.model.PronunciationMedia
import com.example.languagelearning.domain.repository.MediaUploadFailure
import com.example.languagelearning.domain.repository.PronunciationRepository
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody

sealed interface UploadOutcome {
    data class Ready(val media: PronunciationMedia) : UploadOutcome
    /** Try the same upload (same clientRequestId) again later. */
    data object Retry : UploadOutcome
    data class Failed(val reason: MediaUploadFailure) : UploadOutcome
}

/**
 * One pass of create media → PUT file → complete. Every pass starts with create because the backend
 * returns the same media with a fresh signed URL for the same clientRequestId; an old URL is never reused.
 */
class MediaUploader(private val repository: PronunciationRepository, private val storage: OkHttpClient) {
    suspend fun upload(file: File, durationMs: Long, purpose: MediaPurpose, clientRequestId: String): UploadOutcome {
        if (!file.isFile) return UploadOutcome.Failed(MediaUploadFailure.FILE_MISSING)
        val size = file.length()
        if (size !in 1..MAX_BYTES || durationMs !in 1..MAX_DURATION_MS) return UploadOutcome.Failed(MediaUploadFailure.REFUSED)
        val media = try {
            repository.createMedia(CreateMediaCommand(WavFormat.CONTENT_TYPE, size, durationMs.toInt(), purpose, clientRequestId))
        } catch (error: Exception) { return classify(error) }
        when {
            media.ready -> return UploadOutcome.Ready(media)
            media.rejected -> return UploadOutcome.Failed(MediaUploadFailure.REJECTED)
        }
        val url = media.uploadUrl ?: return UploadOutcome.Failed(MediaUploadFailure.EXPIRED)
        try { put(url, file) } catch (error: IOException) { return UploadOutcome.Retry }
        val completed = try { repository.completeMedia(media.id) } catch (error: Exception) {
            // 409: the storage does not have the file yet.
            return if (error.errorKind == ErrorKind.CONFLICT) UploadOutcome.Retry else classify(error)
        }
        return when {
            completed.ready -> UploadOutcome.Ready(completed)
            completed.rejected -> UploadOutcome.Failed(MediaUploadFailure.REJECTED)
            else -> UploadOutcome.Retry
        }
    }

    /**
     * Any HTTP answer, even an error, is followed by complete: after a lost response the object may
     * already be stored and a second PUT refused, and only the backend knows whether the file arrived.
     */
    private suspend fun put(url: String, file: File) = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(url).put(file.asRequestBody(WavFormat.CONTENT_TYPE.toMediaType())).build()
        storage.newCall(request).execute().close()
    }

    private fun classify(error: Exception): UploadOutcome {
        if (error is CancellationException) throw error
        return when {
            error.errorKind.retryable -> UploadOutcome.Retry
            error.errorKind == ErrorKind.UNAUTHORIZED -> UploadOutcome.Failed(MediaUploadFailure.SIGNED_OUT)
            else -> UploadOutcome.Failed(MediaUploadFailure.REFUSED)
        }
    }

    companion object {
        const val MAX_BYTES = 10L * 1024 * 1024
        const val MAX_DURATION_MS = 300_000L
    }
}
