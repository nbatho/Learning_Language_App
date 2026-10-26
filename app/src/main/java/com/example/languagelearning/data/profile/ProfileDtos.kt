package com.example.languagelearning.data.profile

/** Request shape from the backend contract. */
data class AssignRoleRequest(
    val userId: String,
    val role: String,
)

/** Request shape from the backend contract. */
data class UpdatePreferencesRequest(
    val preferredLanguage: String? = null,
    val timezone: String? = null,
    val uiLocale: String? = null,
    val explanationLocale: String? = null,
)

/** Request shape from the backend contract. */
data class UpdateProfileRequest(
    val displayName: String? = null,
    val preferredLanguage: String? = null,
    val timezone: String? = null,
    val uiLocale: String? = null,
    val explanationLocale: String? = null,
)

/** Response shape from the backend contract. */
data class UserDto(
    val id: String? = null,
    val displayName: String? = null,
    val email: String? = null,
    val preferredLanguage: String? = null,
    val timezone: String? = null,
    val uiLocale: String? = null,
    val explanationLocale: String? = null,
    val roles: List<String?>? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)
