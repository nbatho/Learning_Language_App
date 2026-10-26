package com.example.languagelearning.data.notification

/** Response shape from the backend contract. */
data class NotificationEventDto(
    val id: String? = null,
    val type: String? = null,
    val scheduledAt: String? = null,
    val status: String? = null,
)

/** Response shape from the backend contract. */
data class NotificationPreferencesDto(
    val enabled: Boolean? = null,
    val timezone: String? = null,
    val quietStart: String? = null,
    val quietEnd: String? = null,
)

/** Request shape from the backend contract. */
data class RegisterDeviceTokenRequest(
    val installationId: String,
    val platform: String,
    val pushToken: String,
)

/** Request shape from the backend contract. */
data class UpdatePreferencesRequest(
    val enabled: Boolean,
    val timezone: String,
    val quietStart: String,
    val quietEnd: String,
)
