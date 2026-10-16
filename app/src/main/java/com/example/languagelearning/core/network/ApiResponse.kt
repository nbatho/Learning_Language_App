package com.example.languagelearning.core.network

/** Success envelope of every backend endpoint: `{ "data": ..., "requestId": ... }`. */
data class ApiResponse<T>(val data: T?, val requestId: String?) {
    // Gson ignores Kotlin null-safety, so a missing `data` must fail here instead of later in the UI.
    fun requireData(): T = data ?: throw ApiError("INVALID_RESPONSE", "Máy chủ trả dữ liệu không hợp lệ. Vui lòng thử lại.", requestId)
}

data class Confirmation(val success: Boolean)
data class Receipt(val id: String, val status: String)
