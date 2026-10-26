package com.example.languagelearning.domain.validation

enum class AccountValidationError { EMAIL, NAME, PASSWORD_SHORT, PASSWORD_BYTES, LOGIN_PASSWORD, OTP }

object AccountValidator {
    fun email(value: String): AccountValidationError? =
        if (value.trim().length <= 320 && value.trim().matches(Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))) null
        else AccountValidationError.EMAIL

    fun name(value: String): AccountValidationError? =
        if (value.trim().length in 1..100) null else AccountValidationError.NAME

    fun newPassword(value: String): AccountValidationError? = when {
        value.length < 8 -> AccountValidationError.PASSWORD_SHORT
        value.toByteArray(Charsets.UTF_8).size > 72 -> AccountValidationError.PASSWORD_BYTES
        else -> null
    }

    fun loginPassword(value: String): AccountValidationError? =
        if (value.isBlank() || value.length > 128) AccountValidationError.LOGIN_PASSWORD else null

    fun otp(value: String): AccountValidationError? =
        if (value.matches(Regex("[0-9]{6}"))) null else AccountValidationError.OTP
}
