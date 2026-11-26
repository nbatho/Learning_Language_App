package com.example.languagelearning.data.auth

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface AuthApi {

    @POST("auth/register")
    suspend fun register(
        @Body body: RegisterRequest
    ): ApiResponse<ReceiptDto>


    @POST("auth/otp/request")
    suspend fun requestOtp(
        @Body body: EmailRequest
    ): ApiResponse<ConfirmationDto>


    @POST("auth/otp/verify")
    suspend fun verifyOtp(
        @Body body: VerifyOtpRequest
    ): ApiResponse<ConfirmationDto>


    @POST("auth/login")
    suspend fun login(
        @Body body: LoginRequest
    ): ApiResponse<AuthSessionDto>


    @POST("auth/google")
    suspend fun googleLogin(
        @Body body: IdTokenRequest
    ): ApiResponse<AuthSessionDto>


    @POST("auth/google/link")
    suspend fun linkGoogle(
        @Header("Authorization") bearer: String,
        @Body body: IdTokenRequest
    ): ApiResponse<ConfirmationDto>


    // GET auth/google/authorize and auth/google/callback are the browser redirect flow; Android signs in
    // with POST auth/google instead and never declares them (decisions-pending.md §14).


    @POST("auth/token/refresh")
    suspend fun refreshToken(
        @Body body: RefreshTokenRequest
    ): ApiResponse<TokensDto>


    @POST("auth/logout")
    suspend fun logout(
        @Header("Authorization") bearer: String
    ): ApiResponse<ConfirmationDto>


    @POST("auth/logout-all")
    suspend fun logoutAll(
        @Header("Authorization") bearer: String
    ): ApiResponse<ConfirmationDto>


    @POST("auth/password/change")
    suspend fun changePassword(
        @Header("Authorization") bearer: String,
        @Body body: ChangePasswordRequest
    ): ApiResponse<ConfirmationDto>


    @POST("auth/password/reset-request")
    suspend fun requestPasswordReset(
        @Body body: EmailRequest
    ): ApiResponse<ConfirmationDto>


    @POST("auth/password/reset")
    suspend fun resetPassword(
        @Body body: ResetPasswordRequest
    ): ApiResponse<ConfirmationDto>
}
