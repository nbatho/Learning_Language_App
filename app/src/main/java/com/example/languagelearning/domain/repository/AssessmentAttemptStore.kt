package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.StoredAttempt

/**
 * Durable per-account memory of each assignment's start request, written before the request is sent so
 * a lost response or a killed app still replays the same clientRequestId.
 */
interface AssessmentAttemptStore {
    suspend fun read(userId: String, assignmentId: String): StoredAttempt?
    suspend fun write(userId: String, assignmentId: String, attempt: StoredAttempt)
}
