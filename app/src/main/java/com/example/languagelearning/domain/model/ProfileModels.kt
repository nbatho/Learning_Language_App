package com.example.languagelearning.domain.model

/** Accounts without a preference continue with Chinese until they change their language from Home. */
fun learningLanguageCode(preferredLanguage: String?): String = if (preferredLanguage == "en") "en" else "zh"

data class AssignRoleCommand(
    val userId: String,
    val role: String,
)

data class LearningPreferences(
    val preferredLanguage: String?, val timezone: String,
    val uiLocale: String, val explanationLocale: String,
)

data class UpdateLearningPreferencesCommand(
    val preferredLanguage: String? = null,
    val timezone: String? = null,
    val uiLocale: String? = null,
    val explanationLocale: String? = null,
)

data class UpdateProfileCommand(
    val displayName: String? = null,
    val preferredLanguage: String? = null,
    val timezone: String? = null,
    val uiLocale: String? = null,
    val explanationLocale: String? = null,
)

data class User(
    val id: String,
    val displayName: String,
    val email: String?, // null for accounts created without an email (backend UserProfile)
    val preferredLanguage: String? = null,
    val timezone: String = "Asia/Ho_Chi_Minh",
    val uiLocale: String = "vi",
    val explanationLocale: String = "vi",
    val roles: List<String> = emptyList(),
)
