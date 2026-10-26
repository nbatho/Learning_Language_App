package com.example.languagelearning.data.profile

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.model.LearningPreferences

fun AssignRoleCommand.toRequest(): AssignRoleRequest = pendingIntegration("mapper:profile.AssignRoleCommand")

fun LearningPreferences.toRequest() = UpdatePreferencesRequest(preferredLanguage, timezone, uiLocale, explanationLocale)

fun UpdateLearningPreferencesCommand.toRequest(): UpdatePreferencesRequest = UpdatePreferencesRequest(preferredLanguage = preferredLanguage, timezone = timezone, uiLocale = uiLocale, explanationLocale = explanationLocale)

fun UpdateProfileCommand.toRequest(): UpdateProfileRequest = UpdateProfileRequest(displayName = displayName, preferredLanguage = preferredLanguage, timezone = timezone, uiLocale = uiLocale, explanationLocale = explanationLocale)

fun UserDto.toDomain(): User = User(
    id = id.requireField("User.id"),
    displayName = displayName.requireField("User.displayName"),
    email = email,
    preferredLanguage = preferredLanguage,
    timezone = timezone.requireField("User.timezone"),
    uiLocale = uiLocale.requireField("User.uiLocale"),
    explanationLocale = explanationLocale.requireField("User.explanationLocale"),
    roles = roles.requireField("User.roles").mapRequired { it },
)
