package com.example.languagelearning.data.features

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

/** The backend sends all 12 flags; an absent flag is treated as disabled, as the backend does. */
fun FeatureFlagsDto.toDomain(courseId: String): FeatureFlags = FeatureFlags(courseId, buildSet {
    mapOf(
        LearningFeature.VOCABULARY to vocabulary, LearningFeature.SRS to srs, LearningFeature.GRAMMAR to grammar,
        LearningFeature.LISTENING to listening, LearningFeature.READING to reading, LearningFeature.WRITING to writing,
        LearningFeature.SPEAKING to speaking, LearningFeature.PRONUNCIATION to pronunciation, LearningFeature.OCR to ocr,
        LearningFeature.ASSESSMENT to assessment, LearningFeature.GAMES to games, LearningFeature.PLANNER to planner,
    ).forEach { (feature, enabled) -> if (enabled == true) add(feature) }
})

fun UpdateCourseFeaturesCommand.toRequest(): UpdateCourseFeaturesRequest = pendingIntegration("mapper:features.UpdateCourseFeaturesCommand")

fun UpdateLanguageFeaturesCommand.toRequest(): UpdateLanguageFeaturesRequest = pendingIntegration("mapper:features.UpdateLanguageFeaturesCommand")
