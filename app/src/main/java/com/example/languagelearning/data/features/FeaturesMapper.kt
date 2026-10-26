package com.example.languagelearning.data.features

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun FeatureFlagsDto.toDomain(): FeatureFlags = pendingIntegration("mapper:features.FeatureFlags")

fun UpdateCourseFeaturesCommand.toRequest(): UpdateCourseFeaturesRequest = pendingIntegration("mapper:features.UpdateCourseFeaturesCommand")

fun UpdateLanguageFeaturesCommand.toRequest(): UpdateLanguageFeaturesRequest = pendingIntegration("mapper:features.UpdateLanguageFeaturesCommand")
