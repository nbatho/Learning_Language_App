package com.example.languagelearning.core.network

import com.example.languagelearning.domain.model.User
import retrofit2.http.*

/** Backend `/users`; function names follow the backend handlers in `users.contract.js`. */
interface UserApi {
    @GET("users/me") suspend fun getProfile(@Header("Authorization") bearer: String): ApiResponse<User>
    @PATCH("users/me") suspend fun updateProfile(@Header("Authorization") bearer: String, @Body body: UpdateProfileRequest): ApiResponse<User>
}

// Gson skips null fields, so PATCH only sends what was set.
data class UpdateProfileRequest(
    val displayName: String? = null,
    val preferredLanguage: String? = null,
    val timezone: String? = null,
    val uiLocale: String? = null,
    val explanationLocale: String? = null,
)
