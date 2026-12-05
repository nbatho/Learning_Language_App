package com.example.languagelearning.domain.model

data class AuthSession(val accessToken: String, val refreshToken: String, val expiresAt: String, val user: User)

class GoogleCredential(val email: String, val idToken: String)

data class EmailCommand(
    val email: String,
)

data class IdTokenCommand(
    val idToken: String,
)

data class LoginCommand(
    val email: String,
    val password: String,
)

data class RefreshTokenCommand(
    val refreshToken: String,
)

data class RegisterCommand(
    val email: String,
    val password: String,
    val displayName: String,
)

data class ResetPasswordCommand(
    val token: String,
    val newPassword: String,
)

data class SessionState(
    val loading: Boolean = true, val user: User? = null, val error: Throwable? = null,
    val expiredUserId: String? = null,
)

data class Tokens(val accessToken: String, val refreshToken: String, val expiresAt: String)

data class VerifyOtpCommand(
    val email: String,
    val code: String,
)
