package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface HandwritingRepository {
    suspend fun getStudyContent(languageCode: String): HanziStudyContent
    suspend fun listStrokeGuides(languageCode: String, limit: Int?, cursor: String?): Paged<RadicalSummary>
    suspend fun getStrokeGuide(character: String, languageCode: String?): RadicalGuide
}
