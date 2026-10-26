package com.example.languagelearning.data.handwriting

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.HandwritingRepository

/** Contract scaffold only; not registered in AppContainer. */
class DefaultHandwritingRepository(
    private val api: HandwritingApi,
    private val session: SessionManager,
) : HandwritingRepository {
    override suspend fun listStrokeGuides(languageCode: String, limit: Int?, cursor: String?): List<RadicalSummary> =
        pendingIntegration("/api/v2/handwriting/guides")

    override suspend fun getStrokeGuide(character: String, languageCode: String?): RadicalGuide =
        pendingIntegration("/api/v2/handwriting/guides/:character")
}
