package com.example.languagelearning.data.auth

import com.example.languagelearning.core.network.*
import com.example.languagelearning.core.security.SessionManager
import com.example.languagelearning.domain.repository.AuthRepository

internal const val EMAIL_UNAVAILABLE = "Chưa gửi được email. Vui lòng thử lại sau."
internal const val GOOGLE_REJECTED = "Google chưa xác thực được tài khoản. Hãy thử lại."
internal const val GOOGLE_CONFLICT = "Google này trùng email với tài khoản khác. Đăng nhập bằng email rồi liên kết Google trong hồ sơ."

class ApiAuthRepository(private val api: AuthApi, private val session: SessionManager) : AuthRepository {
    override suspend fun register(name: String, email: String, password: String) {
        apiCall(409 to "Email đã đăng ký. Hãy đăng nhập hoặc gửi lại mã xác minh.", 503 to EMAIL_UNAVAILABLE) {
            api.register(RegisterRequest(email.trim(), password, name.trim()))
        }
    }

    override suspend fun requestOtp(email: String) {
        apiCall(503 to EMAIL_UNAVAILABLE) { api.requestOtp(EmailRequest(email.trim())) }
    }

    override suspend fun verifyOtp(email: String, code: String) {
        apiCall(401 to "Mã sai, hết hạn hoặc đã vượt số lần thử. Hãy yêu cầu mã mới.") {
            api.verifyOtp(VerifyOtpRequest(email.trim(), code))
        }
    }

    override suspend fun login(email: String, password: String) {
        val version = session.version
        val result = try {
            apiCall(401 to "Email hoặc mật khẩu chưa đúng.") { api.login(LoginRequest(email.trim(), password)).requireData() }
        } catch (error: ApiError) {
            // AuthViewModel opens the OTP screen for this code.
            if (error.status == 403) throw ApiError("EMAIL_NOT_VERIFIED", "Hãy xác minh email trước khi đăng nhập.", error.requestId, 403)
            throw error
        }
        session.accept(result, version)
    }

    override suspend fun googleLogin(idToken: String) {
        val version = session.version
        val result = apiCall(401 to GOOGLE_REJECTED, 403 to "Tài khoản này chưa hoạt động.", 409 to GOOGLE_CONFLICT) {
            api.googleLogin(IdTokenRequest(idToken)).requireData()
        }
        session.accept(result, version)
    }

    override suspend fun requestReset(email: String) {
        apiCall(503 to EMAIL_UNAVAILABLE) { api.requestPasswordReset(EmailRequest(email.trim())) }
    }

    override suspend fun reset(token: String, password: String) {
        val version = session.version
        apiCall(401 to "Liên kết đã hết hạn hoặc đã dùng. Hãy yêu cầu liên kết mới.") {
            api.resetPassword(ResetPasswordRequest(token, password))
        }
        // The backend revokes every session after a reset.
        if (session.version == version) session.clear()
    }
}
