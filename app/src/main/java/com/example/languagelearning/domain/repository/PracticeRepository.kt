package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.model.PracticeSession

/** Objective lesson sessions; Writing/Speaking self-practice remains a separate flow. */
interface PracticeRepository {
    suspend fun startPracticeSession(lessonId: String, contentVersion: Int, clientRequestId: String): PracticeSession
    suspend fun getPracticeSession(sessionId: String): PracticeSession
    suspend fun abandonPracticeSession(sessionId: String): PracticeSession

    suspend fun listWritingPrompts(courseId: String, limit: Int?, cursor: String?): List<PracticePrompt>
    suspend fun listSpeakingPrompts(courseId: String, limit: Int?, cursor: String?): List<PracticePrompt>
    suspend fun recordSelfPractice(command: RecordSelfPracticeCommand): com.example.languagelearning.domain.model.Receipt
}
