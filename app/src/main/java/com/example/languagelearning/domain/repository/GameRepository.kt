package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface GameRepository {
    suspend fun startSession(command: StartSessionCommand): GameSession
    suspend fun getSession(sessionId: String): GameSession
    suspend fun submitAnswer(sessionId: String, command: SubmitGameAnswerCommand): SubmitAnswerResult
    suspend fun finishSession(sessionId: String): GameSession
}
