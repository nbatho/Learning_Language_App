package com.example.languagelearning.data.grammar

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.GrammarRepository

/** Registered in AppContainer; methods throw API_NOT_INTEGRATED until the feature is integrated. */
class DefaultGrammarRepository(
    private val api: GrammarApi,
    private val session: SessionManager,
) : GrammarRepository {
    override suspend fun listIncorrectGrammarExercises(languageCode: String, limit: Int?, cursor: String?): List<com.example.languagelearning.domain.model.Exercise> =
        pendingIntegration("/api/v2/grammar/incorrect-exercises")

    override suspend fun listGrammarPoints(languageCode: String, level: String?, limit: Int?, cursor: String?): List<GrammarPoint> =
        pendingIntegration("/api/v2/grammar")

    override suspend fun listGrammarExercises(grammarPointId: String): List<com.example.languagelearning.domain.model.Exercise> =
        pendingIntegration("/api/v2/grammar/:grammarPointId/exercises")

    override suspend fun getGrammarPoint(grammarPointId: String): GrammarPoint =
        pendingIntegration("/api/v2/grammar/:grammarPointId")
}
