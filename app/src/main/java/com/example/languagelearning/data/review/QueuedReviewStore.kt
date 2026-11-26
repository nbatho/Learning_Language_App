package com.example.languagelearning.data.review

import com.example.languagelearning.data.sync.QueuedWrites
import com.example.languagelearning.data.sync.WriteKind
import com.example.languagelearning.data.sync.queuedWrite
import com.example.languagelearning.domain.model.SubmitReviewCommand
import com.example.languagelearning.domain.repository.PendingReviewStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class QueuedReviewStore(
    private val writes: QueuedWrites,
    private val legacy: FilePendingReviewStore,
) : PendingReviewStore {
    private val migration = Mutex()

    override suspend fun read(userId: String): List<SubmitReviewCommand> {
        migrate(userId)
        return writes.pending(userId, WriteKind.REVIEW).map { write ->
            val body = write.body(SubmitReviewRequest::class.java)
            SubmitReviewCommand(body.cardId, body.rating, body.expectedVersion, body.clientRequestId, body.courseId)
        }
    }

    suspend fun migrate(userId: String) = migration.withLock {
        val saved = legacy.read(userId)
        if (saved.isEmpty()) return@withLock
        for (command in saved) add(userId, command)
        legacy.clear(userId)
    }

    override suspend fun add(userId: String, command: SubmitReviewCommand) {
        writes.stage(userId, queuedWrite(WriteKind.REVIEW, command.clientRequestId, command.toRequest(), command.cardId))
    }

    override suspend fun remove(userId: String, requestId: String) = Unit // Delivery removes confirmed or rejected writes.
}
