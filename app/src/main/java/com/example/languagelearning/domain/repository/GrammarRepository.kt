package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface GrammarRepository {
    suspend fun listIncorrectGrammarExercises(languageCode: String, limit: Int?, cursor: String?): Paged<Exercise>
    suspend fun listGrammarPoints(languageCode: String, level: String?, limit: Int?, cursor: String?): Paged<GrammarPoint>
    suspend fun listGrammarExercises(grammarPointId: String): List<Exercise>
    suspend fun getGrammarPoint(grammarPointId: String): GrammarPoint
}
