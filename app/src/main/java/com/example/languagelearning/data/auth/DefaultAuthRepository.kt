package com.example.languagelearning.data.auth

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.AuthRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

internal const val EMAIL_UNAVAILABLE = "Chưa gửi được email. Vui lòng thử lại sau."
internal const val GOOGLE_REJECTED = "Google chưa xác thực được tài khoản. Hãy thử lại."
internal const val GOOGLE_CONFLICT = "Google này trùng email với tài khoản khác. Đăng nhập bằng email rồi liên kết Google trong hồ sơ."

/** [onPasswordSignIn] receives the user ID after a password sign-in, which proves the account has a password. */
class DefaultAuthRepository(private val api: AuthApi, private val session: SessionManager,
    private val onPasswordSignIn: (userId: String) -> Unit = {}) : AuthRepository {

    override suspend fun register(name: String, email: String, password: String) {
        apiCall(409 to "Email đã đăng ký. Hãy đăng nhập hoặc gửi lại mã xác minh.", 503 to EMAIL_UNAVAILABLE) {
            api.register(RegisterCommand(email.trim(), password, name.trim()).toRequest()).mapData { receipt ->
                receipt.id.requireField("id"); receipt.status.requireField("status"); Unit
            }
        }
    }

    override suspend fun requestOtp(email: String) {
        apiCall(503 to EMAIL_UNAVAILABLE) { api.requestOtp(EmailCommand(email.trim()).toRequest()).requireConfirmation() }
    }

    override suspend fun verifyOtp(email: String, code: String) {
        apiCall(401 to "Mã sai, hết hạn hoặc đã vượt số lần thử. Hãy yêu cầu mã mới.") {
            api.verifyOtp(VerifyOtpCommand(email.trim(), code).toRequest()).requireConfirmation()
        }
    }

    override suspend fun login(email: String, password: String) {
        val version = session.version
        val result = authenticatePassword(email, password)
        session.accept(result, version)
        onPasswordSignIn(result.user.id)
    }

    private suspend fun authenticatePassword(email: String, password: String): AuthSession =
        try {
            apiCall(401 to "Email hoặc mật khẩu chưa đúng.") { api.login(LoginCommand(email.trim(), password).toRequest()).mapData { it.toDomain() } }
        } catch (error: AppException) {
            // AuthViewModel opens the OTP screen for this code.
            if (error.status == 403) throw AppException("EMAIL_NOT_VERIFIED", "Hãy xác minh email trước khi đăng nhập.", error.requestId, 403)
            throw error
        }

    override suspend fun loginAndLinkGoogle(credential: GoogleCredential, password: String) {
        val version = session.version
        val result = authenticatePassword(credential.email, password)
        val bearer = "Bearer ${result.accessToken}"
        try {
            apiCall(
                401 to "Phiên xác nhận đã hết hạn. Hãy chọn lại tài khoản Google.",
                409 to "Tài khoản đã có liên kết Google khác. Bạn có thể đăng nhập bằng mật khẩu.",
            ) {
                api.linkGoogle(bearer, IdTokenCommand(credential.idToken).toRequest()).requireConfirmation()
            }
            session.accept(result, version)
        } catch (error: Exception) {
            withContext(NonCancellable) { runCatching { api.logout(bearer).requireConfirmation() } }
            throw error
        }
        onPasswordSignIn(result.user.id)
    }

    override suspend fun googleLogin(idToken: String) {
        val version = session.version
        val result = apiCall(401 to GOOGLE_REJECTED, 403 to "Tài khoản này chưa hoạt động.", 409 to GOOGLE_CONFLICT) {
            api.googleLogin(IdTokenCommand(idToken).toRequest()).mapData { it.toDomain() }
        }
        session.accept(result, version)
    }

    override suspend fun requestReset(email: String) {
        apiCall(503 to EMAIL_UNAVAILABLE) { api.requestPasswordReset(EmailCommand(email.trim()).toRequest()).requireConfirmation() }
    }

    override suspend fun reset(token: String, password: String) {
        val version = session.version
        apiCall(401 to "Liên kết đã hết hạn hoặc đã dùng. Hãy yêu cầu liên kết mới.") {
            api.resetPassword(ResetPasswordCommand(token, password).toRequest()).requireConfirmation()
        }
        // The backend revokes every session after a reset.
        if (session.version == version) session.clear()
    }
}
