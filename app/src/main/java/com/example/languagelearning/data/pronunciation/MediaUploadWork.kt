package com.example.languagelearning.data.pronunciation

import android.content.Context
import androidx.work.*
import com.example.languagelearning.domain.model.MediaPurpose
import com.example.languagelearning.domain.repository.MediaUploadFailure
import com.example.languagelearning.domain.repository.MediaUploadQueue
import com.example.languagelearning.domain.repository.MediaUploadStatus
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Implemented by the Application so a worker started in a fresh process reaches the app's uploader. */
interface MediaUploadHost {
    val mediaUploads: WorkManagerMediaUploads
}

/**
 * [MediaUploadQueue] on WorkManager: each upload is unique work named after its clientRequestId, runs
 * when a network is available, retries with backoff and survives the app being closed.
 */
class WorkManagerMediaUploads(
    private val context: Context,
    internal val uploader: MediaUploader,
    internal val currentUserId: () -> String?,
    internal val nowMillis: () -> Long = System::currentTimeMillis,
) : MediaUploadQueue {
    private val work get() = WorkManager.getInstance(context)
    private val enqueues = ConcurrentHashMap<String, Operation>()

    override fun enqueue(userId: String, filePath: String, durationMs: Long, purpose: MediaPurpose): String {
        val id = UUID.randomUUID().toString()
        val request = OneTimeWorkRequestBuilder<MediaUploadWorker>()
            .setInputData(workDataOf(
                KEY_USER to userId, KEY_FILE to filePath, KEY_DURATION to durationMs,
                KEY_PURPOSE to purpose.name, KEY_REQUEST to id, KEY_CREATED to nowMillis(),
            ))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
            .addTag(userTag(userId))
            .build()
        enqueues[id] = work.enqueueUniqueWork(name(id), ExistingWorkPolicy.KEEP, request)
        return id
    }

    override fun status(uploadId: String): Flow<MediaUploadStatus> = flow {
        // enqueueUniqueWork writes to WorkManager's DB asynchronously; wait for it so the initial query
        // does not see an empty list and report FILE_MISSING before the worker is even enqueued.
        enqueues[uploadId]?.let { op ->
            withContext(Dispatchers.IO) { runCatching { op.result.get() } }
            enqueues.remove(uploadId, op)
        }
        emitAll(work.getWorkInfosForUniqueWorkFlow(name(uploadId)).map { infos -> infos.firstOrNull().toStatus() })
    }

    override fun cancel(uploadId: String) {
        enqueues.remove(uploadId)
        work.cancelUniqueWork(name(uploadId))
    }

    /** Called when an account's local data is cleared: its files are gone, so its uploads are too. */
    fun cancelAll(userId: String) { work.cancelAllWorkByTag(userTag(userId)) }

    companion object {
        internal const val KEY_USER = "userId"
        internal const val KEY_FILE = "file"
        internal const val KEY_DURATION = "durationMs"
        internal const val KEY_PURPOSE = "purpose"
        internal const val KEY_REQUEST = "clientRequestId"
        internal const val KEY_CREATED = "createdAt"
        internal const val KEY_MEDIA = "mediaId"
        internal const val KEY_FAILURE = "failure"
        /** The backend expires media 24 h after creation; a later attempt cannot be completed. */
        internal const val LIFETIME_MILLIS = 24L * 60 * 60 * 1000
        private fun name(id: String) = "media-upload:$id"
        private fun userTag(userId: String) = "media-upload-user:$userId"

        internal fun WorkInfo?.toStatus(): MediaUploadStatus = when (this?.state) {
            WorkInfo.State.SUCCEEDED -> outputData.getString(KEY_MEDIA)?.let { MediaUploadStatus.Ready(it) }
                ?: MediaUploadStatus.Failed(MediaUploadFailure.REFUSED)
            WorkInfo.State.FAILED -> MediaUploadStatus.Failed(
                outputData.getString(KEY_FAILURE)?.let { runCatching { MediaUploadFailure.valueOf(it) }.getOrNull() } ?: MediaUploadFailure.REFUSED)
            WorkInfo.State.CANCELLED -> MediaUploadStatus.Failed(MediaUploadFailure.FILE_MISSING)
            null -> MediaUploadStatus.Failed(MediaUploadFailure.FILE_MISSING)
            else -> MediaUploadStatus.Pending
        }
    }
}

class MediaUploadWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val uploads = (applicationContext as? MediaUploadHost)?.mediaUploads ?: return fail(MediaUploadFailure.REFUSED)
        val input = inputData
        val userId = input.getString(WorkManagerMediaUploads.KEY_USER) ?: return fail(MediaUploadFailure.REFUSED)
        // Never send one account's recording with another account's token.
        if (uploads.currentUserId() != userId) return fail(MediaUploadFailure.SIGNED_OUT)
        if (uploads.nowMillis() - input.getLong(WorkManagerMediaUploads.KEY_CREATED, 0) > WorkManagerMediaUploads.LIFETIME_MILLIS) {
            return fail(MediaUploadFailure.EXPIRED)
        }
        val purpose = runCatching { MediaPurpose.valueOf(input.getString(WorkManagerMediaUploads.KEY_PURPOSE)!!) }.getOrNull()
            ?: return fail(MediaUploadFailure.REFUSED)
        val outcome = uploads.uploader.upload(
            File(input.getString(WorkManagerMediaUploads.KEY_FILE) ?: return fail(MediaUploadFailure.FILE_MISSING)),
            input.getLong(WorkManagerMediaUploads.KEY_DURATION, 0), purpose,
            input.getString(WorkManagerMediaUploads.KEY_REQUEST) ?: return fail(MediaUploadFailure.REFUSED),
        )
        return when (outcome) {
            is UploadOutcome.Ready -> Result.success(workDataOf(WorkManagerMediaUploads.KEY_MEDIA to outcome.media.id))
            UploadOutcome.Retry -> Result.retry()
            is UploadOutcome.Failed -> fail(outcome.reason)
        }
    }

    private fun fail(reason: MediaUploadFailure) = Result.failure(workDataOf(WorkManagerMediaUploads.KEY_FAILURE to reason.name))
}
