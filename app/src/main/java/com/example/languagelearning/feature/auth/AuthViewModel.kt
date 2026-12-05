package com.example.languagelearning.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.*
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.GoogleCredential
import com.example.languagelearning.domain.repository.AuthRepository
import com.example.languagelearning.domain.validation.AccountValidator
import com.example.languagelearning.feature.auth.navigation.AuthRoutes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val name: String = "", val email: String = "", val password: String = "", val code: String = "", val confirm: String = "",
    val busy: Boolean = false, val error: String? = null, val message: String? = null,
    val nameError: String? = null, val emailError: String? = null, val passwordError: String? = null,
    val codeError: String? = null, val confirmError: String? = null,
    val destination: String? = null,
    val resendAvailableAt: Long = 0,
    val googleLinkEmail: String? = null,
)

class AuthViewModel(private val repository: AuthRepository, private val savedState: SavedStateHandle = SavedStateHandle()) : ViewModel() {
    private val mutableState = MutableStateFlow(AuthUiState(
        email = savedState.get<String>("verificationEmail").orEmpty(),
        resendAvailableAt = savedState.get<Long>("resendAvailableAt") ?: 0,
    ))
    val state = mutableState.asStateFlow()
    private var resetToken = ""
    private var pendingGoogleLink: GoogleCredential? = null
    fun name(value: String) { mutableState.value = state.value.copy(name = value, nameError = null) }
    fun email(value: String) { mutableState.value = state.value.copy(email = value, emailError = null) }
    fun password(value: String) { mutableState.value = state.value.copy(password = value, passwordError = null) }
    fun code(value: String) { mutableState.value = state.value.copy(code = value.filter(Char::isDigit).take(6), codeError = null) }
    fun confirm(value: String) { mutableState.value = state.value.copy(confirm = value, confirmError = null) }
    fun navigated() { mutableState.value = state.value.copy(destination = null) }
    fun clearSecrets() {
        resetToken = ""
        pendingGoogleLink = null
        savedState.remove<String>("verificationEmail")
        savedState.remove<Long>("resendAvailableAt")
        mutableState.value = AuthUiState()
    }

    private fun markCodeRequested(email: String) {
        val deadline = System.currentTimeMillis() + 60_000L
        savedState["verificationEmail"] = email.trim()
        savedState["resendAvailableAt"] = deadline
        mutableState.value = state.value.copy(resendAvailableAt = deadline)
    }
    fun openReset(token: String?) {
        pendingGoogleLink = null
        resetToken = token.orEmpty()
        mutableState.value = AuthUiState(destination = AuthRoutes.NewPassword, error = if (resetToken.isBlank()) "Liên kết thiếu token. Hãy yêu cầu liên kết mới." else null)
    }
    fun register() {
        val s = state.value
        val next = s.copy(nameError = nameError(s.name), emailError = emailError(s.email), passwordError = passwordError(s.password))
        mutableState.value = next
        if (next.nameError != null || next.emailError != null || next.passwordError != null) return
        submit {
            repository.register(s.name, s.email, s.password)
            markCodeRequested(s.email)
            mutableState.value = state.value.copy(password = "", destination = AuthRoutes.VerifyEmailAwaitingCode)
        }
    }
    fun login() {
        val s = state.value
        val next = s.copy(emailError = emailError(s.email), passwordError = AccountValidator.loginPassword(s.password)?.message())
        mutableState.value = next
        if (next.emailError != null || next.passwordError != null) return
        submit {
            try {
                repository.login(s.email, s.password)
                clearSecrets()
            } catch (error: AppException) {
                if (error.code != "EMAIL_NOT_VERIFIED") throw error
                openEmailVerification(s.email)
            }
        }
    }
    fun verify() {
        val s = state.value
        val next = s.copy(emailError = emailError(s.email), codeError = AccountValidator.otp(s.code)?.message())
        mutableState.value = next
        if (next.codeError != null || next.emailError != null) return
        submit {
            repository.verifyOtp(s.email, s.code)
            clearSecrets()
            mutableState.value = state.value.copy(email = s.email, destination = AuthRoutes.Login, message = "Email đã xác minh. Bạn có thể đăng nhập.")
        }
    }
    fun resend() {
        val s = state.value
        if (s.resendAvailableAt > System.currentTimeMillis()) return
        val error = emailError(s.email)
        mutableState.value = s.copy(emailError = error)
        if (error != null) return
        submit {
            repository.requestOtp(s.email)
            markCodeRequested(s.email)
            mutableState.value = state.value.copy(code = "", message = "Đã yêu cầu mã mới. Kiểm tra email nếu tài khoản đang chờ xác minh.")
        }
    }
    fun requestReset() {
        val s = state.value
        val error = emailError(s.email)
        mutableState.value = s.copy(emailError = error)
        if (error != null) return
        submit { repository.requestReset(s.email); mutableState.value = state.value.copy(destination = AuthRoutes.ResetEmailSent) }
    }
    fun reset() {
        val s = state.value
        val next = s.copy(passwordError = passwordError(s.password), confirmError = if (s.password == s.confirm) null else "Hai mật khẩu chưa khớp.")
        mutableState.value = next
        if (next.passwordError != null || next.confirmError != null) return
        if (resetToken.isBlank()) { mutableState.value = next.copy(error = "Liên kết thiếu token. Hãy yêu cầu liên kết mới."); return }
        submit {
            repository.reset(resetToken, s.password)
            clearSecrets()
            mutableState.value = state.value.copy(destination = AuthRoutes.Login, message = "Đã đặt mật khẩu mới. Vui lòng đăng nhập lại.")
        }
    }
    fun google(getCredential: suspend () -> GoogleCredential?) = submit {
        val credential = getCredential() ?: return@submit
        try {
            repository.googleLogin(credential.idToken)
            clearSecrets()
        } catch (error: AppException) {
            if (error.status != 409 || emailError(credential.email) != null) throw error
            pendingGoogleLink = credential
            mutableState.value = state.value.copy(googleLinkEmail = credential.email, password = "", passwordError = null)
        }
    }

    fun cancelGoogleLink() {
        if (state.value.busy) return
        pendingGoogleLink = null
        mutableState.value = state.value.copy(googleLinkEmail = null, password = "", passwordError = null, error = null)
    }

    fun confirmGoogleLink() {
        val credential = pendingGoogleLink ?: return
        val password = state.value.password
        val error = AccountValidator.loginPassword(password)?.message()
        mutableState.value = state.value.copy(passwordError = error)
        if (error != null) return
        submit {
            try {
                repository.loginAndLinkGoogle(credential, password)
                clearSecrets()
            } catch (error: AppException) {
                if (error.code != "EMAIL_NOT_VERIFIED") throw error
                openEmailVerification(credential.email)
            }
        }
    }

    private suspend fun openEmailVerification(email: String) {
        pendingGoogleLink = null
        val previousEmail = savedState.get<String>("verificationEmail")
        savedState["verificationEmail"] = email.trim()
        mutableState.value = state.value.copy(
            email = email, password = "", googleLinkEmail = null, destination = AuthRoutes.VerifyEmailAwaitingCode,
        )
        if (!email.trim().equals(previousEmail, ignoreCase = true) ||
            savedState.get<Long>("resendAvailableAt")?.let { it > System.currentTimeMillis() } != true) {
            repository.requestOtp(email)
            markCodeRequested(email)
        }
    }
    private fun submit(block: suspend () -> Unit) {
        if (state.value.busy) return
        mutableState.value = state.value.copy(busy = true, error = null, message = null)
        viewModelScope.launch {
            try { block() } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(error = errorMessage(error))
            } finally { mutableState.value = state.value.copy(busy = false) }
        }
    }
}
