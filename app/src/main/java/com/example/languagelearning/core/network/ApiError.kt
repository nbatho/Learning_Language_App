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

suspend fun <T> apiCall(block: suspend () -> T): T = try { block() } catch (error: HttpException) {
    val json = runCatching { JsonParser.parseString(error.response()?.errorBody()?.string()).asJsonObject }.getOrNull()
    val code = json?.getAsJsonObject("error")?.get("code")?.asString ?: "HTTP_${error.code()}"
    val message = when (code) {
        "INVALID_CREDENTIALS" -> "Email hoặc mật khẩu chưa đúng."
        "EMAIL_NOT_VERIFIED" -> "Hãy xác minh email trước khi đăng nhập."
        "INVALID_OTP" -> "Mã sai, hết hạn hoặc đã vượt số lần thử. Hãy yêu cầu mã mới."
        "INVALID_RESET_TOKEN" -> "Liên kết đã hết hạn hoặc đã dùng. Hãy yêu cầu liên kết mới."
        "IDENTITY_CONFLICT" -> "Google này trùng email với tài khoản khác. Đăng nhập bằng email rồi liên kết Google trong hồ sơ."
        "EMAIL_UNAVAILABLE" -> "Chưa gửi được email. Vui lòng thử gửi lại."
        "EMAIL_NOT_CONFIGURED", "AUTH_NOT_CONFIGURED", "GOOGLE_NOT_CONFIGURED" -> "Dịch vụ tài khoản chưa được cấu hình."
        "VALIDATION_ERROR" -> "Thông tin chưa hợp lệ. Kiểm tra các trường đã nhập."
        "EMAIL_IN_USE", "ACCOUNT_EXISTS" -> "Email đã được sử dụng. Đăng nhập hoặc gửi lại mã xác minh."
        else -> when (error.code()) {
            401 -> "Phiên đã hết hạn. Vui lòng đăng nhập lại."
            403 -> "Bạn chưa có quyền thực hiện thao tác này."
            409 -> "Thông tin đã tồn tại hoặc đang bị xung đột."
            429 -> "Bạn thao tác quá nhanh. Hãy chờ một lúc rồi thử lại."
            503 -> "Dịch vụ tạm thời chưa sẵn sàng. Hãy thử lại sau."
            else -> "Máy chủ chưa xử lý được yêu cầu. Vui lòng thử lại."
        }
    }
    throw ApiError(code, message, json?.get("requestId")?.asString, error.code())
}
