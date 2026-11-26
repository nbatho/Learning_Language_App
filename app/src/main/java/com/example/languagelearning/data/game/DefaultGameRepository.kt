package com.example.languagelearning.data.game

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.GameRepository

/** Registered in AppContainer; methods throw API_NOT_INTEGRATED until the feature is integrated. */
class DefaultGameRepository(
    private val api: GameApi,
    private val session: SessionManager,
) : GameRepository {
    override suspend fun startSession(command: StartSessionCommand): GameSession =
        pendingIntegration("/api/v2/games/sessions")

    override suspend fun getSession(sessionId: String): GameSession =
        pendingIntegration("/api/v2/games/sessions/:sessionId")

    override suspend fun submitAnswer(sessionId: String, command: SubmitGameAnswerCommand): SubmitAnswerResult =
        pendingIntegration("/api/v2/games/sessions/:sessionId/answers")

    override suspend fun finishSession(sessionId: String): GameSession =
        pendingIntegration("/api/v2/games/sessions/:sessionId/finish")
}
