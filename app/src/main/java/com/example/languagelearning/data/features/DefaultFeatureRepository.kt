package com.example.languagelearning.data.features

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.FeatureRepository

/** Registered in AppContainer; methods throw API_NOT_INTEGRATED until the feature is integrated. */
class DefaultFeatureRepository(
    private val api: FeatureApi,
    private val session: SessionManager,
) : FeatureRepository {
    override suspend fun getAvailableFeatures(courseId: String): FeatureFlags =
        pendingIntegration("/api/v2/features/courses/:courseId")

    override suspend fun updateLanguageFeatures(languageCode: String, command: UpdateLanguageFeaturesCommand): FeatureFlags =
        pendingIntegration("/api/v2/features/languages/:languageCode")

    override suspend fun updateCourseFeatures(courseId: String, command: UpdateCourseFeaturesCommand): FeatureFlags =
        pendingIntegration("/api/v2/features/courses/:courseId")
}
