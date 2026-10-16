package com.example.languagelearning.domain.model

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

data class Tokens(val accessToken: String, val refreshToken: String, val expiresAt: String)
data class AuthSession(val accessToken: String, val refreshToken: String, val expiresAt: String, val user: User)
