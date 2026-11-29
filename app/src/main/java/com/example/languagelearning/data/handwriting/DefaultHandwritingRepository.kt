package com.example.languagelearning.data.handwriting

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.HandwritingRepository

private const val CHINESE_ONLY = "Hướng dẫn bộ thủ chỉ dành cho tiếng Trung."

class DefaultHandwritingRepository(
    private val api: HandwritingApi,
    private val session: SessionManager,
) : HandwritingRepository {
    override suspend fun getStudyContent(languageCode: String): HanziStudyContent =
        apiCall(422 to CHINESE_ONLY) {
            session.authorized { api.getStudyContent(it, languageCode).mapData { dto -> dto.toDomain() } }
        }

    override suspend fun listStrokeGuides(languageCode: String, limit: Int?, cursor: String?): Paged<RadicalSummary> =
        apiCall(422 to CHINESE_ONLY) {
            session.authorized { api.listStrokeGuides(it, languageCode, limit, cursor).mapData { page -> page.toRadicals() } }
        }

    override suspend fun getStrokeGuide(character: String, languageCode: String?): RadicalGuide =
        apiCall(404 to "Không tìm thấy hướng dẫn cho bộ thủ này.", 422 to CHINESE_ONLY) {
            session.authorized { api.getStrokeGuide(it, character.trim(), languageCode).mapData { dto -> dto.toDomain() } }
        }
}
