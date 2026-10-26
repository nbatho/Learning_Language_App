package com.example.languagelearning.domain.error

data class FieldViolation(val field: String, val message: String)

/** Error contract independent of Android, Retrofit and serialization. */
class AppException(
    val code: String,
    override val message: String,
    val requestId: String? = null,
    val status: Int? = null,
    val details: List<FieldViolation> = emptyList(),
    cause: Throwable? = null,
) : Exception(message, cause)
