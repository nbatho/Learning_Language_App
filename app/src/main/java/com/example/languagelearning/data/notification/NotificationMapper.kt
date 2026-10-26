package com.example.languagelearning.data.notification

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun NotificationEventDto.toDomain(): NotificationEvent = pendingIntegration("mapper:notification.NotificationEvent")

fun NotificationPreferencesDto.toDomain(): NotificationPreferences = pendingIntegration("mapper:notification.NotificationPreferences")

fun RegisterDeviceTokenCommand.toRequest(): RegisterDeviceTokenRequest = pendingIntegration("mapper:notification.RegisterDeviceTokenCommand")

fun UpdateNotificationPreferencesCommand.toRequest(): UpdatePreferencesRequest = pendingIntegration("mapper:notification.UpdateNotificationPreferencesCommand")
