package com.example.languagelearning.data.notification

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.NotificationRepository

/** Registered in AppContainer; methods throw API_NOT_INTEGRATED until the feature is integrated. */
class DefaultNotificationRepository(
    private val api: NotificationApi,
    private val session: SessionManager,
) : NotificationRepository {
    override suspend fun getPreferences(): NotificationPreferences =
        pendingIntegration("/api/v2/notifications/preferences")

    override suspend fun updatePreferences(command: UpdateNotificationPreferencesCommand): NotificationPreferences =
        pendingIntegration("/api/v2/notifications/preferences")

    override suspend fun registerDeviceToken(command: RegisterDeviceTokenCommand): com.example.languagelearning.domain.model.Receipt =
        pendingIntegration("/api/v2/notifications/devices")

    override suspend fun revokeDeviceToken(deviceId: String): Unit =
        pendingIntegration("/api/v2/notifications/devices/:deviceId")

    override suspend fun listEvents(limit: Int?, cursor: String?): List<NotificationEvent> =
        pendingIntegration("/api/v2/notifications/events")
}
