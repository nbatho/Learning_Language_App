package com.example.languagelearning.data.features

import com.example.languagelearning.core.network.apiCall
import com.example.languagelearning.core.network.mapData
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.FeatureRepository
import java.util.concurrent.ConcurrentHashMap

class DefaultFeatureRepository(
    private val api: FeatureApi,
    private val session: SessionManager,
) : FeatureRepository {
    // Flags describe the course, not the account, so the cache survives sign-in changes.
    private val cache = ConcurrentHashMap<String, FeatureFlags>()

    override suspend fun getAvailableFeatures(courseId: String, refresh: Boolean): FeatureFlags {
        val id = courseId.trim()
        if (!refresh) cache[id]?.let { return it }
        return apiCall(404 to "Không tìm thấy khóa học đã phát hành.") {
            session.authorized { api.getAvailableFeatures(it, id).mapData { dto -> dto.toDomain(id) } }
        }.also { cache[id] = it }
    }

    override fun cachedFeatures(courseId: String): FeatureFlags? = cache[courseId.trim()]

    override suspend fun updateLanguageFeatures(languageCode: String, command: UpdateLanguageFeaturesCommand): FeatureFlags =
        pendingIntegration("/api/v2/features/languages/:languageCode")

    override suspend fun updateCourseFeatures(courseId: String, command: UpdateCourseFeaturesCommand): FeatureFlags =
        pendingIntegration("/api/v2/features/courses/:courseId")
}
