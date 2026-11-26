package com.example.languagelearning.data.sync

import android.content.Context
import androidx.work.*
import com.example.languagelearning.LearningApplication
import java.io.IOException
import java.util.concurrent.TimeUnit

internal class WriteWork(private val context: Context) {
    private val work get() = WorkManager.getInstance(context)

    fun schedule(user: String) {
        val request = OneTimeWorkRequestBuilder<QueuedWriteWorker>()
            .setInputData(workDataOf("userId" to user))
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()
        work.enqueueUniqueWork("learning-writes:$user", ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }

    fun cancel(user: String) { work.cancelUniqueWork("learning-writes:$user") }
}

class QueuedWriteWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val user = inputData.getString("userId") ?: return Result.failure()
        val app = applicationContext as LearningApplication
        return try {
            if (app.flushWrites(user)) Result.retry() else Result.success()
        } catch (_: IOException) {
            Result.retry()
        }
    }
}
