package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.SubmitReviewCommand

/**
 * Review results not yet confirmed by the backend. Each command keeps its clientRequestId and
 * payload, so a resend after going offline or restarting the app cannot record the rating twice.
 */
interface PendingReviewStore {
    suspend fun read(userId: String): List<SubmitReviewCommand>
    suspend fun add(userId: String, command: SubmitReviewCommand)
    suspend fun remove(userId: String, requestId: String)
}
