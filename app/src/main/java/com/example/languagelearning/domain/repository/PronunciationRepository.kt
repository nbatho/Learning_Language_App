package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface PronunciationRepository {
    suspend fun listTasks(lessonId: String, limit: Int?, cursor: String?): List<PronunciationTask>
    suspend fun getTask(taskId: String): PronunciationTask
    suspend fun listAttempts(taskId: String?, limit: Int?, cursor: String?): List<PronunciationAttempt>
    suspend fun createAttempt(command: CreateAttemptCommand): PronunciationAttempt
    suspend fun getAttempt(attemptId: String): PronunciationAttempt
    /** POST /pronunciation/media; the same clientRequestId returns the same media with a new uploadUrl. */
    suspend fun createMedia(command: CreateMediaCommand): PronunciationMedia
    /** POST /pronunciation/media/:id/complete; 409 while the file has not arrived yet. */
    suspend fun completeMedia(mediaId: String): PronunciationMedia
}
