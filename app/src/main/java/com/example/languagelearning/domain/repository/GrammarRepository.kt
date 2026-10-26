package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface GrammarRepository {
    suspend fun listIncorrectGrammarExercises(languageCode: String, limit: Int?, cursor: String?): List<com.example.languagelearning.domain.model.Exercise>
    suspend fun listGrammarPoints(languageCode: String, level: String?, limit: Int?, cursor: String?): List<GrammarPoint>
    suspend fun listGrammarExercises(grammarPointId: String): List<com.example.languagelearning.domain.model.Exercise>
    suspend fun getGrammarPoint(grammarPointId: String): GrammarPoint
}
