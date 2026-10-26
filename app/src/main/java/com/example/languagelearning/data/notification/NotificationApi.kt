package com.example.languagelearning.data.notification

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface NotificationApi {

    @GET("notifications/preferences")
    suspend fun getPreferences(
        @Header("Authorization") bearer: String
    ): ApiResponse<NotificationPreferencesDto>


    @PUT("notifications/preferences")
    suspend fun updatePreferences(
        @Header("Authorization") bearer: String,
        @Body body: UpdatePreferencesRequest
    ): ApiResponse<NotificationPreferencesDto>


    @POST("notifications/devices")
    suspend fun registerDeviceToken(
        @Header("Authorization") bearer: String,
        @Body body: RegisterDeviceTokenRequest
    ): ApiResponse<ReceiptDto>


    @DELETE("notifications/devices/{deviceId}")
    suspend fun revokeDeviceToken(
        @Header("Authorization") bearer: String,
        @Path("deviceId") deviceId: String
    ): ApiResponse<ConfirmationDto>


    @GET("notifications/events")
    suspend fun listEvents(
        @Header("Authorization") bearer: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<NotificationEventDto>>
}
