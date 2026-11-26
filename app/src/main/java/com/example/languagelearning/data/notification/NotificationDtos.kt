package com.example.languagelearning.data.notification


data class NotificationEventDto(
    val id: String? = null,
    val type: String? = null,
    val scheduledAt: String? = null,
    val status: String? = null,
)


data class NotificationPreferencesDto(
    val enabled: Boolean? = null,
    val timezone: String? = null,
    val quietStart: String? = null,
    val quietEnd: String? = null,
    val reminderLeadMinutes: Int? = null,
    val version: Int? = null,
)


data class RegisterDeviceTokenRequest(
    val installationId: String,
    val platform: String,
    val pushToken: String,
)


data class UpdatePreferencesRequest(
    val enabled: Boolean,
    val timezone: String,
    val quietStart: String,
    val quietEnd: String,
    /** Left out (null) keeps the stored value. */
    val reminderLeadMinutes: Int? = null,
)
