package com.example.languagelearning.data.auth

/** Response shape from the backend contract. */
data class AuthSessionDto(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAt: String? = null,
    val user: com.example.languagelearning.data.profile.UserDto? = null,
)

/** Request shape from the backend contract. */
data class EmailRequest(
    val email: String,
)

/** Request shape from the backend contract. */
data class IdTokenRequest(
    val idToken: String,
)

/** Request shape from the backend contract. */
data class LoginRequest(
    val email: String,
    val password: String,
)

/** Request shape from the backend contract. */
data class RefreshTokenRequest(
    val refreshToken: String,
)

/** Request shape from the backend contract. */
data class RegisterRequest(
    val email: String,
    val password: String,
    val displayName: String,
)

/** Request shape from the backend contract. */
data class ResetPasswordRequest(
    val token: String,
    val newPassword: String,
)

/** Response shape from the backend contract. */
data class TokensDto(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAt: String? = null,
)

/** Request shape from the backend contract. */
data class VerifyOtpRequest(
    val email: String,
    val code: String,
)
