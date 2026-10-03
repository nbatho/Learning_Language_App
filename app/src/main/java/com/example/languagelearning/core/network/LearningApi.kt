package com.example.languagelearning.core.network

import com.example.languagelearning.domain.model.*
import retrofit2.http.*

data class ApiResponse<T>(val data: T, val requestId: String?)
data class Confirmation(val success: Boolean)
data class Registration(val id: String, val status: String)

interface LearningApi {
    @POST("auth/register") suspend fun register(@Body body: Map<String, String>): ApiResponse<Registration>
    @POST("auth/otp/request") suspend fun requestOtp(@Body body: Map<String, String>): ApiResponse<Confirmation>
    @POST("auth/otp/verify") suspend fun verifyOtp(@Body body: Map<String, String>): ApiResponse<Confirmation>
    @POST("auth/login") suspend fun login(@Body body: Map<String, String>): ApiResponse<AuthSession>
    @POST("auth/google") suspend fun googleLogin(@Body body: Map<String, String>): ApiResponse<AuthSession>
    @POST("auth/google/link") suspend fun linkGoogle(@Header("Authorization") bearer: String, @Body body: Map<String, String>): ApiResponse<Confirmation>
    @POST("auth/token/refresh") suspend fun refresh(@Body body: Map<String, String>): ApiResponse<Tokens>
    @POST("auth/logout") suspend fun logout(@Header("Authorization") bearer: String): ApiResponse<Confirmation>
    @POST("auth/password/reset-request") suspend fun requestReset(@Body body: Map<String, String>): ApiResponse<Confirmation>
    @POST("auth/password/reset") suspend fun reset(@Body body: Map<String, String>): ApiResponse<Confirmation>
    @GET("users/me") suspend fun profile(@Header("Authorization") bearer: String): ApiResponse<User>
    @PATCH("users/me") suspend fun updateProfile(@Header("Authorization") bearer: String, @Body body: Map<String, String>): ApiResponse<User>
}
