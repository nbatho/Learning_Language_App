package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.PracticeSession

/** Objective lesson sessions; Writing/Speaking self-practice remains a separate flow. */
interface PracticeRepository {
    suspend fun startPracticeSession(lessonId: String, contentVersion: Int, clientRequestId: String): PracticeSession
    suspend fun getPracticeSession(sessionId: String): PracticeSession
    suspend fun abandonPracticeSession(sessionId: String): PracticeSession
}
