package com.example.languagelearning.data.notification

import com.example.languagelearning.core.network.*
import retrofit2.http.*

interface NotificationApi {
    /** GET /api/v2/notifications/preferences; authenticated; scaffold only. */
    @GET("notifications/preferences")
    suspend fun getPreferences(
        @Header("Authorization") bearer: String
    ): ApiResponse<NotificationPreferencesDto>

    /** PUT /api/v2/notifications/preferences; authenticated; scaffold only. */
    @PUT("notifications/preferences")
    suspend fun updatePreferences(
        @Header("Authorization") bearer: String,
        @Body body: UpdatePreferencesRequest
    ): ApiResponse<NotificationPreferencesDto>

    /** POST /api/v2/notifications/devices; authenticated; scaffold only. */
    @POST("notifications/devices")
    suspend fun registerDeviceToken(
        @Header("Authorization") bearer: String,
        @Body body: RegisterDeviceTokenRequest
    ): ApiResponse<ReceiptDto>

    /** DELETE /api/v2/notifications/devices/:deviceId; authenticated; scaffold only. */
    @DELETE("notifications/devices/{deviceId}")
    suspend fun revokeDeviceToken(
        @Header("Authorization") bearer: String,
        @Path("deviceId") deviceId: String
    ): ApiResponse<ConfirmationDto>

    /** GET /api/v2/notifications/events; authenticated; scaffold only. */
    @GET("notifications/events")
    suspend fun listEvents(
        @Header("Authorization") bearer: String,
        @Query("limit") limit: Int? = 100,
        @Query("cursor") cursor: String? = null
    ): ApiResponse<Page<NotificationEventDto>>
}
