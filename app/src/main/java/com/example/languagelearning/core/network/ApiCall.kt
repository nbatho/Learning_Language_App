package com.example.languagelearning.core.network

import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.error.FieldViolation
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

/**
 * Converts HTTP failures into [AppException] using only status and the error envelope.
 * [messages] gives a route-specific text per status (e.g. what a 403 means for this route);
 * the backend's own message is never shown or branched on. IOExceptions pass through unchanged
 * so callers can tell "no response" from a definitive rejection.
 */
suspend fun <T> apiCall(vararg messages: Pair<Int, String>, block: suspend () -> T): T = try {
    block()
} catch (error: CancellationException) {
    throw error
} catch (error: HttpException) {
    val status = error.code()
    val body = runCatching { Gson().fromJson(error.response()?.errorBody()?.string(), ApiErrorDto::class.java) }.getOrNull()
    val details = body?.error?.details.orEmpty().mapNotNull { item ->
        if (item?.field == null || item.message == null) null else FieldViolation(item.field, item.message)
    }
    val retryAfter = error.response()?.headers()?.get("Retry-After")?.trim()?.toLongOrNull()?.takeIf { it >= 0 }
    val message = messages.firstOrNull { it.first == status }?.second ?: defaultMessage(status, details, retryAfter)
    throw AppException(body?.error?.code ?: "HTTP_$status", message, body?.requestId, status, details, error, retryAfter)
} catch (error: JsonParseException) {
    throw AppException("INVALID_RESPONSE", "Máy chủ trả dữ liệu không hợp lệ. Vui lòng thử lại.", cause = error)
} catch (error: MalformedJsonException) {
    throw AppException("INVALID_RESPONSE", "Máy chủ trả dữ liệu không hợp lệ. Vui lòng thử lại.", cause = error)
}

private fun defaultMessage(status: Int, details: List<FieldViolation>, retryAfter: Long?): String = when (status) {
    400 -> "Yêu cầu chưa hợp lệ. Kiểm tra thông tin đã nhập."
    401 -> "Phiên đã hết hạn. Vui lòng đăng nhập lại."
    403 -> "Bạn chưa có quyền thực hiện thao tác này."
    404 -> "Không tìm thấy dữ liệu yêu cầu."
    409 -> "Thông tin đã tồn tại hoặc đang bị xung đột."
    413 -> "Dữ liệu gửi lên quá lớn."
    422 -> details.mapNotNull { fieldLabel(it.name) }.distinct().let { fields ->
        if (fields.isEmpty()) "Thông tin chưa hợp lệ. Kiểm tra các trường đã nhập."
        else "Thông tin chưa hợp lệ: " + fields.take(MAX_LISTED_FIELDS).joinToString(", ") +
            (if (fields.size > MAX_LISTED_FIELDS) "…" else "") + "."
    }
    429 -> retryAfter?.let { "Bạn thao tác quá nhanh. Hãy thử lại sau $it giây." }
        ?: "Bạn thao tác quá nhanh. Hãy chờ một lúc rồi thử lại."
    501 -> "Chức năng trên máy chủ chưa được triển khai."
    503 -> retryAfter?.let { "Dịch vụ tạm thời chưa sẵn sàng. Hãy thử lại sau $it giây." }
        ?: "Dịch vụ tạm thời chưa sẵn sàng. Hãy thử lại sau."
    else -> "Máy chủ chưa xử lý được yêu cầu. Vui lòng thử lại."
}

private fun fieldLabel(path: String): String? = when (path.substringAfterLast('.').substringBefore('[')) {
    "email" -> "email"
    "displayName", "name" -> "tên hiển thị"
    "password", "newPassword", "currentPassword" -> "mật khẩu"
    "code", "otp" -> "mã xác minh"
    "weeklyMinutes" -> "phút học mỗi tuần"
    "targetDate" -> "ngày mục tiêu"
    "timezone" -> "múi giờ"
    "availability", "windows", "weekday", "start", "end" -> "giờ rảnh"
    "startsAt", "endsAt", "scheduledAt" -> "ngày giờ học"
    "preferredLanguage" -> "ngôn ngữ học"
    "explanationLocale" -> "ngôn ngữ giải thích"
    else -> null
}

private const val MAX_LISTED_FIELDS = 3
