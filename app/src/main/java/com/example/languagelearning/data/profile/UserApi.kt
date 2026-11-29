package com.example.languagelearning.data.profile

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface UserApi {

    @GET("users/me")
    suspend fun getProfile(
        @Header("Authorization") bearer: String
    ): ApiResponse<UserDto>


    @PATCH("users/me")
    suspend fun updateProfile(
        @Header("Authorization") bearer: String,
        @Body body: UpdateProfileRequest
    ): ApiResponse<UserDto>


    /** Retrofit rejects a body on @DELETE, so the route is declared through @HTTP. */
    @HTTP(method = "DELETE", path = "users/me", hasBody = true)
    suspend fun deleteAccount(
        @Header("Authorization") bearer: String,
        @Body body: DeleteAccountRequest
    ): ApiResponse<ConfirmationDto>


    /**
     * Not called by the app: preferences go through [updateProfile] so the backend can drop this route
     * (decisions-pending.md §13). Kept only while the backend serves it; delete it when the snapshot does.
     */
    @Deprecated("Use updateProfile; the backend plans to remove PATCH /users/me/preferences")
    @PATCH("users/me/preferences")
    suspend fun updatePreferences(
        @Header("Authorization") bearer: String,
        @Body body: UpdatePreferencesRequest
    ): ApiResponse<UserDto>
}
