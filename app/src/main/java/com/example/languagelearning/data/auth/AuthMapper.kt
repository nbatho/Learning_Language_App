package com.example.languagelearning.data.auth

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.profile.*
import com.example.languagelearning.domain.model.*

fun AuthSessionDto.toDomain(): AuthSession = AuthSession(
    accessToken = accessToken.requireField("AuthSession.accessToken"),
    refreshToken = refreshToken.requireField("AuthSession.refreshToken"),
    expiresAt = expiresAt.requireField("AuthSession.expiresAt").requireInstant("expiresAt"),
    user = user.requireField("AuthSession.user").toDomain(),
)

fun EmailCommand.toRequest(): EmailRequest = EmailRequest(email = email)

fun IdTokenCommand.toRequest(): IdTokenRequest = IdTokenRequest(idToken = idToken)

fun LoginCommand.toRequest(): LoginRequest = LoginRequest(email = email, password = password)

fun RefreshTokenCommand.toRequest(): RefreshTokenRequest = RefreshTokenRequest(refreshToken = refreshToken)

fun RegisterCommand.toRequest(): RegisterRequest = RegisterRequest(email = email, password = password, displayName = displayName)

fun ResetPasswordCommand.toRequest(): ResetPasswordRequest = ResetPasswordRequest(token = token, newPassword = newPassword)

fun TokensDto.toDomain(): Tokens = Tokens(
    accessToken = accessToken.requireField("Tokens.accessToken"),
    refreshToken = refreshToken.requireField("Tokens.refreshToken"),
    expiresAt = expiresAt.requireField("Tokens.expiresAt").requireInstant("expiresAt"),
)

fun VerifyOtpCommand.toRequest(): VerifyOtpRequest = VerifyOtpRequest(email = email, code = code)
