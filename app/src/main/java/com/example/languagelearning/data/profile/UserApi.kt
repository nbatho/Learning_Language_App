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


    @PATCH("users/me/preferences")
    suspend fun updatePreferences(
        @Header("Authorization") bearer: String,
        @Body body: UpdatePreferencesRequest
    ): ApiResponse<UserDto>


    @BackendRoles("content_admin")
    @GET("users/roles")
    suspend fun listRoles(
        @Header("Authorization") bearer: String,
        @Query("userId") userId: String
    ): ApiResponse<List<String?>>


    @BackendRoles("content_admin")
    @POST("users/roles")
    suspend fun assignRole(
        @Header("Authorization") bearer: String,
        @Body body: AssignRoleRequest
    ): ApiResponse<ConfirmationDto>


    @BackendRoles("content_admin")
    @DELETE("users/roles/{role}")
    suspend fun revokeRole(
        @Header("Authorization") bearer: String,
        @Path("role") role: String,
        @Query("userId") userId: String
    ): ApiResponse<ConfirmationDto>
}
