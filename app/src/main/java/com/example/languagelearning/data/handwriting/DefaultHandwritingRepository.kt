package com.example.languagelearning.data.handwriting

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.HandwritingRepository

/** Registered in AppContainer; methods throw API_NOT_INTEGRATED until the feature is integrated. */
class DefaultHandwritingRepository(
    private val api: HandwritingApi,
    private val session: SessionManager,
) : HandwritingRepository {
    override suspend fun listStrokeGuides(languageCode: String, limit: Int?, cursor: String?): List<RadicalSummary> =
        pendingIntegration("/api/v2/handwriting/guides")

    override suspend fun getStrokeGuide(character: String, languageCode: String?): RadicalGuide =
        pendingIntegration("/api/v2/handwriting/guides/:character")
}
