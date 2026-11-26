package com.example.languagelearning.data.notification

import com.example.languagelearning.core.network.requireField
import com.example.languagelearning.core.network.requireInstant
import com.example.languagelearning.domain.model.*

fun NotificationEventDto.toDomain() = NotificationEvent(
    id.requireField("NotificationEvent.id"), type.requireField("NotificationEvent.type"),
    scheduledAt.requireField("NotificationEvent.scheduledAt").requireInstant("NotificationEvent.scheduledAt"),
    status.requireField("NotificationEvent.status"),
)

fun NotificationPreferencesDto.toDomain() = NotificationPreferences(
    enabled.requireField("NotificationPreferences.enabled"), timezone.requireField("NotificationPreferences.timezone"),
    quietStart.requireField("NotificationPreferences.quietStart"), quietEnd.requireField("NotificationPreferences.quietEnd"),
    version.requireField("NotificationPreferences.version"),
    reminderLeadMinutes.requireField("NotificationPreferences.reminderLeadMinutes"),
)

fun RegisterDeviceTokenCommand.toRequest() = RegisterDeviceTokenRequest(installationId, platform, pushToken)

fun UpdateNotificationPreferencesCommand.toRequest() =
    UpdatePreferencesRequest(enabled, timezone, quietStart, quietEnd, reminderLeadMinutes?.also { require(it in REMINDER_LEADS) })
