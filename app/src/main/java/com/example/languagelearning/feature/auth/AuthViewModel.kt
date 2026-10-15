package com.example.languagelearning.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.repository.AuthRepository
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
)

fun emailError(email: String): String? = if (email.trim().length <= 320 && email.trim().matches(Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))) null else "Nhập email hợp lệ."
fun nameError(name: String): String? = if (name.trim().isNotEmpty() && name.trim().length <= 100) null else "Tên cần từ 1 đến 100 ký tự."
fun passwordError(password: String): String? = when {
    password.length < 8 -> "Mật khẩu cần ít nhất 8 ký tự."
    password.toByteArray(Charsets.UTF_8).size > 72 -> "Mật khẩu vượt 72 byte UTF-8. Hãy dùng mật khẩu ngắn hơn."
    else -> null
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(AuthUiState())
    val state = mutableState.asStateFlow()
    private var resetToken = ""
    fun name(value: String) { mutableState.value = state.value.copy(name = value, nameError = null) }
    fun email(value: String) { mutableState.value = state.value.copy(email = value, emailError = null) }
    fun password(value: String) { mutableState.value = state.value.copy(password = value, passwordError = null) }
    fun code(value: String) { mutableState.value = state.value.copy(code = value.filter(Char::isDigit).take(6), codeError = null) }
    fun confirm(value: String) { mutableState.value = state.value.copy(confirm = value, confirmError = null) }
    fun navigated() { mutableState.value = state.value.copy(destination = null) }
    fun clearSecrets() { resetToken = ""; mutableState.value = AuthUiState() }
    fun openReset(token: String?) {
        resetToken = token.orEmpty()
        mutableState.value = AuthUiState(destination = "AUTH-09", error = if (resetToken.isBlank()) "Liên kết thiếu token. Hãy yêu cầu liên kết mới." else null)
    }
    fun register() {
        val s = state.value
        val next = s.copy(nameError = nameError(s.name), emailError = emailError(s.email), passwordError = passwordError(s.password))
        mutableState.value = next
        if (next.nameError != null || next.emailError != null || next.passwordError != null) return
        submit { repository.register(s.name, s.email, s.password); mutableState.value = state.value.copy(password = "", destination = "AUTH-04") }
    }
    fun login() {
        val s = state.value
        val next = s.copy(emailError = emailError(s.email), passwordError = if (s.password.isBlank() || s.password.length > 128) "Nhập mật khẩu (tối đa 128 ký tự)." else null)
        mutableState.value = next
        if (next.emailError != null || next.passwordError != null) return
        submit { repository.login(s.email, s.password); clearSecrets() }
    }
    fun verify() {
        val s = state.value
        val next = s.copy(emailError = emailError(s.email), codeError = if (s.code.matches(Regex("[0-9]{6}"))) null else "Nhập mã gồm 6 chữ số.")
        mutableState.value = next
        if (next.codeError != null || next.emailError != null) return
        submit { repository.verifyOtp(s.email, s.code); mutableState.value = state.value.copy(code = "", password = "", destination = "AUTH-05", message = "Email đã xác minh. Bạn có thể đăng nhập.") }
    }
    fun resend() {
        val s = state.value
        val error = emailError(s.email)
        mutableState.value = s.copy(emailError = error)
        if (error != null) return
        submit { repository.requestOtp(s.email); mutableState.value = state.value.copy(destination = "AUTH-04", code = "", message = "Đã yêu cầu mã mới. Kiểm tra email nếu tài khoản đang chờ xác minh.") }
    }
    fun requestReset() {
        val s = state.value
        val error = emailError(s.email)
        mutableState.value = s.copy(emailError = error)
        if (error != null) return
        submit { repository.requestReset(s.email); mutableState.value = state.value.copy(destination = "AUTH-08") }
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
            mutableState.value = state.value.copy(destination = "AUTH-05", message = "Đã đặt mật khẩu mới. Vui lòng đăng nhập lại.")
        }
    }
    fun google(getToken: suspend () -> String?) = submit {
        getToken()?.let { repository.googleLogin(it); clearSecrets() }
    }
    private fun submit(block: suspend () -> Unit) {
        if (state.value.busy) return
        mutableState.value = state.value.copy(busy = true, error = null, message = null)
        viewModelScope.launch {
            try { block() } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(error = errorMessage(error),
                    destination = if (error is ApiError && error.code == "EMAIL_NOT_VERIFIED") "AUTH-04" else null)
            } finally { mutableState.value = state.value.copy(busy = false) }
        }
    }
}
