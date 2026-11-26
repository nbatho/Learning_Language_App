package com.example.languagelearning.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.core.ui.error.message
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.repository.AccountSecurityStore
import com.example.languagelearning.domain.repository.ProfileRepository
import com.example.languagelearning.domain.validation.AccountValidator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChangePasswordUiState(
    val current: String = "", val new: String = "", val confirmation: String = "",
    val currentError: String? = null, val newError: String? = null, val confirmationError: String? = null,
    val busy: Boolean = false, val error: String? = null,
    /** The password changed; the form is replaced by the confirmation until the screen closes. */
    val done: Boolean = false,
    val passwordless: Boolean = false,
)

class ChangePasswordViewModel(private val profile: ProfileRepository, private val security: AccountSecurityStore) : ViewModel() {
    private val mutableState = MutableStateFlow(ChangePasswordUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var job: Job? = null

    /** Switching account discards anything typed for the previous one. */
    fun initialize(id: String?) {
        if (userId == id) return
        job?.cancel()
        userId = id
        mutableState.value = ChangePasswordUiState(passwordless = id != null && id in security.passwordlessAccounts.value)
    }

    fun current(value: String) { mutableState.value = state.value.copy(current = value, currentError = null, error = null) }
    fun new(value: String) { mutableState.value = state.value.copy(new = value, newError = null, error = null) }
    fun confirmation(value: String) { mutableState.value = state.value.copy(confirmation = value, confirmationError = null, error = null) }

    fun submit() {
        val s = state.value
        if (s.busy || s.passwordless) return
        val errors = AccountValidator.passwordChange(s.current, s.new, s.confirmation)
        mutableState.value = s.copy(currentError = errors.current?.message(), newError = errors.new?.message(),
            confirmationError = errors.confirmation?.message(), error = null)
        if (!errors.valid) return
        val owner = userId ?: return
        mutableState.value = state.value.copy(busy = true)
        job = viewModelScope.launch {
            try {
                profile.changePassword(s.current, s.new)
                if (userId == owner) mutableState.value = ChangePasswordUiState(done = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (userId == owner) failed(owner, error)
            } finally {
                if (userId == owner) mutableState.value = state.value.copy(busy = false)
            }
        }
    }

    private fun failed(owner: String, error: Exception) {
        val app = error as? AppException
        mutableState.value = when (app?.kind) {
            // 403: the current password is wrong; keep the new one so only the first field is retyped.
            ErrorKind.FORBIDDEN -> state.value.copy(current = "", currentError = app.message)
            // 409: Google-only account. Remember it so the security screen hides the password form.
            ErrorKind.CONFLICT -> {
                security.markPasswordless(owner, true)
                ChangePasswordUiState(passwordless = true, error = app.message)
            }
            // 422 names the fields; anything not about the current password concerns the new one.
            ErrorKind.VALIDATION -> {
                val currentOnly = app.fieldErrors.keys == setOf("currentPassword")
                state.value.copy(currentError = app.message.takeIf { currentOnly }, newError = app.message.takeUnless { currentOnly })
            }
            else -> state.value.copy(error = errorMessage(error))
        }
    }
}
