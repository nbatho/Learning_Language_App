package com.example.languagelearning.data.auth

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface AuthApi {
    /** POST /api/v2/auth/register; public. */
    @POST("auth/register")
    suspend fun register(
        @Body body: RegisterRequest
    ): ApiResponse<ReceiptDto>

    /** POST /api/v2/auth/otp/request; public. */
    @POST("auth/otp/request")
    suspend fun requestOtp(
        @Body body: EmailRequest
    ): ApiResponse<ConfirmationDto>

    /** POST /api/v2/auth/otp/verify; public. */
    @POST("auth/otp/verify")
    suspend fun verifyOtp(
        @Body body: VerifyOtpRequest
    ): ApiResponse<ConfirmationDto>

    /** POST /api/v2/auth/login; public. */
    @POST("auth/login")
    suspend fun login(
        @Body body: LoginRequest
    ): ApiResponse<AuthSessionDto>

    /** POST /api/v2/auth/google; public. */
    @POST("auth/google")
    suspend fun googleLogin(
        @Body body: IdTokenRequest
    ): ApiResponse<AuthSessionDto>

    /** POST /api/v2/auth/google/link; authenticated. */
    @POST("auth/google/link")
    suspend fun linkGoogle(
        @Header("Authorization") bearer: String,
        @Body body: IdTokenRequest
    ): ApiResponse<ConfirmationDto>

    /** GET /api/v2/auth/google/authorize; public; scaffold only. */
    @GET("auth/google/authorize")
    suspend fun googleAuthorize(): retrofit2.Response<Unit>

    /** GET /api/v2/auth/google/callback; public; scaffold only. */
    @GET("auth/google/callback")
    suspend fun googleCallback(
        @Query("state") state: String,
        @Query("code") code: String? = null,
        @Query("error") error: String? = null,
        @Query("error_description") error_description: String? = null,
        @Query("scope") scope: String? = null,
        @Query("authuser") authuser: String? = null,
        @Query("prompt") prompt: String? = null,
        @Query("hd") hd: String? = null
    ): ApiResponse<AuthSessionDto>

    /** POST /api/v2/auth/token/refresh; public. */
    @POST("auth/token/refresh")
    suspend fun refreshToken(
        @Body body: RefreshTokenRequest
    ): ApiResponse<TokensDto>

    /** POST /api/v2/auth/logout; authenticated. */
    @POST("auth/logout")
    suspend fun logout(
        @Header("Authorization") bearer: String
    ): ApiResponse<ConfirmationDto>

    /** POST /api/v2/auth/password/reset-request; public. */
    @POST("auth/password/reset-request")
    suspend fun requestPasswordReset(
        @Body body: EmailRequest
    ): ApiResponse<ConfirmationDto>

    /** POST /api/v2/auth/password/reset; public. */
    @POST("auth/password/reset")
    suspend fun resetPassword(
        @Body body: ResetPasswordRequest
    ): ApiResponse<ConfirmationDto>
}
