package com.example.languagelearning.data.profile


data class AssignRoleRequest(
    val userId: String,
    val role: String,
)


/** Password accounts send [password]; Google-only accounts send a fresh [idToken]. */
data class DeleteAccountRequest(
    val password: String? = null,
    val idToken: String? = null,
)


data class UpdatePreferencesRequest(
    val preferredLanguage: String? = null,
    val timezone: String? = null,
    val uiLocale: String? = null,
    val explanationLocale: String? = null,
)


data class UpdateProfileRequest(
    val displayName: String? = null,
    val preferredLanguage: String? = null,
    val timezone: String? = null,
    val uiLocale: String? = null,
    val explanationLocale: String? = null,
)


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
