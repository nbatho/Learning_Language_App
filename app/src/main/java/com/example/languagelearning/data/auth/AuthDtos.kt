package com.example.languagelearning.data.auth


data class AuthSessionDto(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAt: String? = null,
    val user: com.example.languagelearning.data.profile.UserDto? = null,
)


data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String,
)


data class EmailRequest(
    val email: String,
)


data class IdTokenRequest(
    val idToken: String,
)


data class LoginRequest(
    val email: String,
    val password: String,
)


data class RefreshTokenRequest(
    val refreshToken: String,
)


data class RegisterRequest(
    val email: String,
    val password: String,
    val displayName: String,
)


data class ResetPasswordRequest(
    val token: String,
    val newPassword: String,
)


data class TokensDto(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresAt: String? = null,
)


data class VerifyOtpRequest(
    val email: String,
    val code: String,
)
