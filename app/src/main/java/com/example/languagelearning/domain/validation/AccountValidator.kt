package com.example.languagelearning.domain.validation

enum class AccountValidationError {
    EMAIL, NAME, PASSWORD_SHORT, PASSWORD_BYTES, LOGIN_PASSWORD, OTP, PASSWORD_SAME, PASSWORD_MISMATCH,
}

/** Per-field errors of the change-password form; all null means the form can be sent. */
data class PasswordChangeErrors(
    val current: AccountValidationError? = null,
    val new: AccountValidationError? = null,
    val confirmation: AccountValidationError? = null,
) {
    val valid: Boolean get() = current == null && new == null && confirmation == null
}

object AccountValidator {
    fun email(value: String): AccountValidationError? =
        if (value.trim().length <= 320 && value.trim().matches(Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))) null
        else AccountValidationError.EMAIL

    fun name(value: String): AccountValidationError? =
        if (value.trim().length in 1..100) null else AccountValidationError.NAME

    /** Backend rule: 8 characters minimum and at most 72 bytes once encoded as UTF-8 (bcrypt limit). */
    fun newPassword(value: String): AccountValidationError? = when {
        value.length < 8 -> AccountValidationError.PASSWORD_SHORT
        value.toByteArray(Charsets.UTF_8).size > 72 -> AccountValidationError.PASSWORD_BYTES
        else -> null
    }

    fun loginPassword(value: String): AccountValidationError? =
        if (value.isBlank() || value.length > 128) AccountValidationError.LOGIN_PASSWORD else null

    fun otp(value: String): AccountValidationError? =
        if (value.matches(Regex("[0-9]{6}"))) null else AccountValidationError.OTP

    /** POST /auth/password/change: the backend also rejects a new password equal to the current one. */
    fun passwordChange(current: String, new: String, confirmation: String) = PasswordChangeErrors(
        current = loginPassword(current),
        new = newPassword(new) ?: if (new == current) AccountValidationError.PASSWORD_SAME else null,
        confirmation = if (confirmation != new) AccountValidationError.PASSWORD_MISMATCH else null,
    )
}
