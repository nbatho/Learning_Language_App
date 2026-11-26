package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface FeatureRepository {
    /** Effective flags of a course, cached per course; [refresh] bypasses the cache and replaces it. */
    suspend fun getAvailableFeatures(courseId: String, refresh: Boolean = false): FeatureFlags
    /** Last flags loaded for [courseId] in this process, without a request. */
    fun cachedFeatures(courseId: String): FeatureFlags?
    // content_admin only; kept for the contract and never offered in the learner UI.
    suspend fun updateLanguageFeatures(languageCode: String, command: UpdateLanguageFeaturesCommand): FeatureFlags
    suspend fun updateCourseFeatures(courseId: String, command: UpdateCourseFeaturesCommand): FeatureFlags
}
