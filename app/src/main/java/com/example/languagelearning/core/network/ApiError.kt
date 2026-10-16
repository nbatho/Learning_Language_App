package com.example.languagelearning.core.network

import com.google.gson.JsonParser
import retrofit2.HttpException
import java.io.IOException

class ApiError(val code: String, override val message: String, val requestId: String? = null, val status: Int? = null) : Exception(message)

fun errorMessage(error: Throwable): String = when (error) {
    is ApiError -> error.message
    is IOException -> "Không kết nối được máy chủ. Kiểm tra mạng rồi thử lại."
    else -> "Không thể hoàn tất. Vui lòng thử lại."
}

/**
 * Converts HTTP failures into [ApiError]. The backend sends one `error.code` per HTTP status
 * (`shared/errors/app-error.js`), so each endpoint passes [messages] to explain what a status means for it,
 * e.g. `apiCall(401 to "Email hoặc mật khẩu chưa đúng.") { ... }`.
 */
suspend fun <T> apiCall(vararg messages: Pair<Int, String>, block: suspend () -> T): T = try { block() } catch (error: HttpException) {
    val status = error.code()
    val json = runCatching { JsonParser.parseString(error.response()?.errorBody()?.string()).asJsonObject }.getOrNull()
    val code = runCatching { json?.getAsJsonObject("error")?.get("code")?.asString }.getOrNull() ?: "HTTP_$status"
    val requestId = runCatching { json?.get("requestId")?.asString }.getOrNull()
    val message = messages.firstOrNull { it.first == status }?.second ?: when (status) {
        400 -> "Yêu cầu chưa hợp lệ. Kiểm tra thông tin đã nhập."
        401 -> "Phiên đã hết hạn. Vui lòng đăng nhập lại."
        403 -> "Bạn chưa có quyền thực hiện thao tác này."
        404 -> "Không tìm thấy dữ liệu yêu cầu."
        409 -> "Thông tin đã tồn tại hoặc đang bị xung đột."
        413 -> "Dữ liệu gửi lên quá lớn."
        422 -> "Thông tin chưa hợp lệ. Kiểm tra các trường đã nhập."
        429 -> "Bạn thao tác quá nhanh. Hãy chờ một lúc rồi thử lại."
        503 -> "Dịch vụ tạm thời chưa sẵn sàng. Hãy thử lại sau."
        else -> "Máy chủ chưa xử lý được yêu cầu. Vui lòng thử lại."
    }
    throw ApiError(code, message, requestId, status)
}
