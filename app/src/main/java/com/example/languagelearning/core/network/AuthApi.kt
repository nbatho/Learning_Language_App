package com.example.languagelearning.core.network

import com.example.languagelearning.domain.model.AuthSession
import com.example.languagelearning.domain.model.Tokens
import retrofit2.http.*

/** Backend `/auth`; function names follow the backend handlers in `auth.contract.js`. */
interface AuthApi {
    @POST("auth/register") suspend fun register(@Body body: RegisterRequest): ApiResponse<Receipt>
    @POST("auth/otp/request") suspend fun requestOtp(@Body body: EmailRequest): ApiResponse<Confirmation>
    @POST("auth/otp/verify") suspend fun verifyOtp(@Body body: VerifyOtpRequest): ApiResponse<Confirmation>
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): ApiResponse<AuthSession>
    @POST("auth/google") suspend fun googleLogin(@Body body: IdTokenRequest): ApiResponse<AuthSession>
    @POST("auth/google/link") suspend fun linkGoogle(@Header("Authorization") bearer: String, @Body body: IdTokenRequest): ApiResponse<Confirmation>
    @POST("auth/token/refresh") suspend fun refreshToken(@Body body: RefreshTokenRequest): ApiResponse<Tokens>
    @POST("auth/logout") suspend fun logout(@Header("Authorization") bearer: String): ApiResponse<Confirmation>
    @POST("auth/password/reset-request") suspend fun requestPasswordReset(@Body body: EmailRequest): ApiResponse<Confirmation>
    @POST("auth/password/reset") suspend fun resetPassword(@Body body: ResetPasswordRequest): ApiResponse<Confirmation>
}

data class RegisterRequest(val email: String, val password: String, val displayName: String)
data class EmailRequest(val email: String)
data class VerifyOtpRequest(val email: String, val code: String)
data class LoginRequest(val email: String, val password: String)
data class IdTokenRequest(val idToken: String)
data class RefreshTokenRequest(val refreshToken: String)
data class ResetPasswordRequest(val token: String, val newPassword: String)
