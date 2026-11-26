package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface PronunciationRepository {
    /** All approved tasks of a lesson, in exercise order. */
    suspend fun listTasks(lessonId: String): List<PronunciationTask>
    suspend fun getTask(taskId: String): PronunciationTask
    /** The learner's own attempts, newest first. */
    suspend fun listAttempts(taskId: String?, limit: Int?, cursor: String?): PronunciationAttemptPage
    /** 202 with a pending attempt; the same clientRequestId returns the same attempt. */
    suspend fun createAttempt(command: CreateAttemptCommand): PronunciationAttempt
    suspend fun getAttempt(attemptId: String): PronunciationAttempt
    /** POST /pronunciation/media; the same clientRequestId returns the same media with a new uploadUrl. */
    suspend fun createMedia(command: CreateMediaCommand): PronunciationMedia
    /** POST /pronunciation/media/:id/complete; 409 while the file has not arrived yet. */
    suspend fun completeMedia(mediaId: String): PronunciationMedia
}
