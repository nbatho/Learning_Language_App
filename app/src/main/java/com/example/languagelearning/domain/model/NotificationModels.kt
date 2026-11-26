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
    /** Minutes before a planned task its reminder is sent; one of [REMINDER_LEADS]. */
    val reminderLeadMinutes: Int = DEFAULT_REMINDER_LEAD,
)

/** Choices the backend accepts for the study reminder lead time. */
val REMINDER_LEADS = listOf(0, 5, 10, 15, 30, 60)
const val DEFAULT_REMINDER_LEAD = 15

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
    /** Null keeps the stored lead time. */
    val reminderLeadMinutes: Int? = null,
)
