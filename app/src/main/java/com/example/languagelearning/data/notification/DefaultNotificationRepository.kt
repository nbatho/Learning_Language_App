package com.example.languagelearning.data.notification

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.NotificationRepository

class DefaultNotificationRepository(
    private val api: NotificationApi,
    private val session: SessionManager,
) : NotificationRepository {
    override suspend fun getPreferences() = request {
        api.getPreferences(it).mapData(NotificationPreferencesDto::toDomain)
    }

    override suspend fun updatePreferences(command: UpdateNotificationPreferencesCommand) = request {
        api.updatePreferences(it, command.toRequest()).mapData(NotificationPreferencesDto::toDomain)
    }

    override suspend fun registerDeviceToken(command: RegisterDeviceTokenCommand) = request {
        api.registerDeviceToken(it, command.toRequest()).mapData { dto ->
            Receipt(dto.id.requireField("Device.id"), dto.status.requireField("Device.status"))
        }
    }

    override suspend fun revokeDeviceToken(deviceId: String) = request {
        api.revokeDeviceToken(it, deviceId).requireConfirmation()
    }

    override suspend fun listEvents(limit: Int?, cursor: String?) = request {
        api.listEvents(it, limit, cursor).mapData { page ->
            Paged(page.items.requireField("events.items").mapRequired(NotificationEventDto::toDomain), page.nextCursor)
        }
    }

    private suspend fun <T> request(block: suspend (String) -> T) = apiCall { session.authorized(block) }
}
