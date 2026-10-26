package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface FeatureRepository {
    suspend fun getAvailableFeatures(courseId: String): FeatureFlags
    suspend fun updateLanguageFeatures(languageCode: String, command: UpdateLanguageFeaturesCommand): FeatureFlags
    suspend fun updateCourseFeatures(courseId: String, command: UpdateCourseFeaturesCommand): FeatureFlags
}
