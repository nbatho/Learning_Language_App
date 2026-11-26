package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface NotificationRepository {
    suspend fun getPreferences(): NotificationPreferences
    suspend fun updatePreferences(command: UpdateNotificationPreferencesCommand): NotificationPreferences
    suspend fun registerDeviceToken(command: RegisterDeviceTokenCommand): com.example.languagelearning.domain.model.Receipt
    suspend fun revokeDeviceToken(deviceId: String): Unit
    suspend fun listEvents(limit: Int?, cursor: String?): Paged<NotificationEvent>
}
