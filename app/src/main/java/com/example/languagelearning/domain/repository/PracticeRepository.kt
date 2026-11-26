package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.model.PracticeSession

/** Objective lesson sessions, plus Writing/Speaking self-practice prompts and their completion records. */
interface PracticeRepository {
    suspend fun startPracticeSession(lessonId: String, contentVersion: Int, clientRequestId: String): PracticeSession
    suspend fun getPracticeSession(sessionId: String): PracticeSession
    suspend fun abandonPracticeSession(sessionId: String): PracticeSession

    suspend fun listWritingPrompts(courseId: String, limit: Int?, cursor: String?): PracticePromptPage
    suspend fun listSpeakingPrompts(courseId: String, limit: Int?, cursor: String?): PracticePromptPage
    suspend fun recordSelfPractice(command: RecordSelfPracticeCommand): com.example.languagelearning.domain.model.Receipt
}
