package com.example.languagelearning.core.network

/** Success envelope of every backend endpoint: `{ "data": ..., "requestId": ... }`. */
data class ApiResponse<T>(val data: T?, val requestId: String?) {
    // Gson ignores Kotlin null-safety, so a missing `data` must fail here instead of later in the UI.
    fun requireData(): T = data ?: throw ApiError("INVALID_RESPONSE", "Máy chủ trả dữ liệu không hợp lệ. Vui lòng thử lại.", requestId)
}

data class Confirmation(val success: Boolean)
data class Receipt(val id: String, val status: String)

data class Page<T>(val items: List<T>, val nextCursor: String?)

/** Follow the server cursor, preserving ordering and rejecting a broken pagination loop. */
suspend fun <T> collectPages(fetch: suspend (String?) -> Page<T>): List<T> {
    val items = mutableListOf<T>()
    val cursors = mutableSetOf<String>()
    var cursor: String? = null
    do {
        val page = fetch(cursor)
        items.addAll(page.items)
        cursor = page.nextCursor
        if (cursor != null && !cursors.add(cursor)) {
            throw ApiError("INVALID_RESPONSE", "Máy chủ trả phân trang không hợp lệ. Vui lòng thử lại.")
        }
    } while (cursor != null)
    return items
}
