package com.example.languagelearning.core.ui.error

import com.example.languagelearning.domain.validation.AccountValidationError
import com.example.languagelearning.domain.validation.AccountValidator

fun AccountValidationError.message(): String = when (this) {
    AccountValidationError.EMAIL -> "Nhập email hợp lệ."
    AccountValidationError.NAME -> "Tên cần từ 1 đến 100 ký tự."
    AccountValidationError.PASSWORD_SHORT -> "Mật khẩu cần ít nhất 8 ký tự."
    AccountValidationError.PASSWORD_BYTES -> "Mật khẩu vượt 72 byte UTF-8. Hãy dùng mật khẩu ngắn hơn."
    AccountValidationError.LOGIN_PASSWORD -> "Nhập mật khẩu (tối đa 128 ký tự)."
    AccountValidationError.OTP -> "Nhập mã gồm 6 chữ số."
}

fun emailError(value: String): String? = AccountValidator.email(value)?.message()
fun nameError(value: String): String? = AccountValidator.name(value)?.message()
fun passwordError(value: String): String? = AccountValidator.newPassword(value)?.message()
