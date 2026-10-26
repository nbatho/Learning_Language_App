package com.example.languagelearning.core.network

import com.example.languagelearning.domain.error.AppException

fun <T> ApiResponse<T>.requireData(): T = data ?: throw invalidResponse("data", requestId)

fun <T, R> ApiResponse<T>.mapData(mapper: (T) -> R): R = try {
    mapper(requireData())
} catch (error: AppException) {
    if (error.code != "INVALID_RESPONSE" || error.requestId != null) throw error
    throw AppException(error.code, error.message, requestId, error.status, error.details, error)
}

fun ApiResponse<ConfirmationDto>.requireConfirmation() {
    mapData { if (it.success != true) throw invalidResponse("success") }
}

fun invalidResponse(field: String, requestId: String? = null) = AppException(
    "INVALID_RESPONSE", "Máy chủ trả dữ liệu không hợp lệ ($field). Vui lòng thử lại.", requestId,
)

fun <T : Any> T?.requireField(field: String): T = this ?: throw invalidResponse(field)

fun <T : Any, R> List<T?>.mapRequired(mapper: (T) -> R): List<R> =
    mapIndexed { index, item -> mapper(item.requireField("items[$index]")) }

fun Map<String, Boolean?>.requireFlags(): Map<String, Boolean> =
    mapValues { (key, value) -> value.requireField(key) }

fun String.requireInstant(field: String): String {
    try { java.time.Instant.parse(this) } catch (_: java.time.format.DateTimeParseException) {
        throw invalidResponse(field)
    }
    return this
}
