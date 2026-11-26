package com.example.languagelearning.domain.model

data class NotificationEvent(
    val id: String,
    val type: String,
    val scheduledAt: String,
    val status: String,
)

data class NotificationPreferences(
    val enabled: Boolean,
    val timezone: String,
    val quietStart: String,
    val quietEnd: String,
    val version: Int,
)

data class RegisterDeviceTokenCommand(
    val installationId: String,
    val platform: String,
    val pushToken: String,
)

data class UpdateNotificationPreferencesCommand(
    val enabled: Boolean,
    val timezone: String,
    val quietStart: String,
    val quietEnd: String,
)
