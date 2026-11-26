package com.example.languagelearning.data.grammar

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.exercise.toDomain
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.GrammarRepository

private const val FEATURE_OFF = "Ngữ pháp chưa được mở cho ngôn ngữ này."
private const val NOT_FOUND = "Không tìm thấy điểm ngữ pháp này."

class DefaultGrammarRepository(
    private val api: GrammarApi,
    private val session: SessionManager,
) : GrammarRepository {
    override suspend fun listIncorrectGrammarExercises(languageCode: String, limit: Int?, cursor: String?): Paged<Exercise> =
        apiCall(403 to FEATURE_OFF) {
            session.authorized { api.listIncorrectGrammarExercises(it, languageCode, limit, cursor).mapData { page -> page.toExercises() } }
        }

    override suspend fun listGrammarPoints(languageCode: String, level: String?, limit: Int?, cursor: String?): Paged<GrammarPoint> =
        apiCall(403 to FEATURE_OFF) {
            session.authorized {
                api.listGrammarPoints(it, languageCode, level?.trim()?.ifEmpty { null }, limit, cursor).mapData { page -> page.toGrammarPoints() }
            }
        }

    override suspend fun listGrammarExercises(grammarPointId: String): List<Exercise> = apiCall(404 to NOT_FOUND) {
        session.authorized { api.listGrammarExercises(it, grammarPointId.trim()).mapData { list -> list.mapRequired { dto -> dto.toDomain() } } }
    }

    override suspend fun getGrammarPoint(grammarPointId: String): GrammarPoint = apiCall(404 to NOT_FOUND) {
        session.authorized { api.getGrammarPoint(it, grammarPointId.trim()).mapData { dto -> dto.toDomain() } }
    }
}
