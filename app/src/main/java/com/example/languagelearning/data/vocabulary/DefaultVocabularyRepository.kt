package com.example.languagelearning.data.vocabulary

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.VocabularyRepository

/** Registered in AppContainer; methods throw API_NOT_INTEGRATED until the feature is integrated. */
class DefaultVocabularyRepository(
    private val api: VocabularyApi,
    private val session: SessionManager,
) : VocabularyRepository {
    override suspend fun searchLexemes(languageCode: String, q: String, limit: Int?, cursor: String?): List<Lexeme> =
        pendingIntegration("/api/v2/vocabulary/search")

    override suspend fun listTopics(languageCode: String): List<Topic> =
        pendingIntegration("/api/v2/vocabulary/topics")

    override suspend fun listTopicLexemes(topicId: String, limit: Int?, cursor: String?): List<Lexeme> =
        pendingIntegration("/api/v2/vocabulary/topics/:topicId/lexemes")

    override suspend fun listLessonLexemes(lessonId: String): List<Lexeme> =
        pendingIntegration("/api/v2/vocabulary/lessons/:lessonId/lexemes")

    override suspend fun getLexeme(lexemeId: String): Lexeme =
        pendingIntegration("/api/v2/vocabulary/:lexemeId")
}
