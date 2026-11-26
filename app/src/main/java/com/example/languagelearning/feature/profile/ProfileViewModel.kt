package com.example.languagelearning.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.files.LocalDataInfo
import com.example.languagelearning.core.files.LocalUserData
import com.example.languagelearning.core.notification.ReminderScheduler
import com.example.languagelearning.core.preferences.*
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.core.ui.error.message
import com.example.languagelearning.core.ui.error.nameError
import com.example.languagelearning.domain.validation.AccountValidator
import com.example.languagelearning.domain.model.LearningPreferences
import com.example.languagelearning.domain.model.learningLanguageCode
import com.example.languagelearning.domain.repository.ProfileRepository
import com.example.languagelearning.domain.repository.SessionRepository
import com.example.languagelearning.feature.auth.navigation.AuthRoutes
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ProfileUiState(
    val name: String = "", val busy: Boolean = false, val error: String? = null, val message: String? = null,
    val nameError: String? = null, val reminder: ReminderSettings = ReminderSettings(),
    val theme: AppTheme = AppTheme.System, val data: LocalDataInfo = LocalDataInfo(),
    val destination: String? = null,
    val preferences: LearningPreferences = LearningPreferences(null, "Asia/Ho_Chi_Minh", "vi", "vi"),
    val preferencesError: String? = null,
    val localDataCleared: Boolean = false,
)

class ProfileViewModel(
    private val profile: ProfileRepository,
    private val session: SessionRepository,
    private val settings: AppSettings,
    private val localData: LocalUserData,
    private val reminders: ReminderScheduler,
) : ViewModel() {
    private val mutableState = MutableStateFlow(ProfileUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var accountJob = SupervisorJob(viewModelScope.coroutineContext[Job])
    private var accountScope = CoroutineScope(viewModelScope.coroutineContext + accountJob)
    fun initialize(id: String?) {
        if (userId == id) return
        accountJob.cancel()
        accountJob = SupervisorJob(viewModelScope.coroutineContext[Job])
        accountScope = CoroutineScope(viewModelScope.coroutineContext + accountJob)
        userId = id
        mutableState.value = ProfileUiState()
        if (id == null) return
        mutableState.value = ProfileUiState(name = session.state.value.user?.displayName.orEmpty(),
            reminder = settings.reminder(id), theme = settings.theme.value,
            preferences = session.state.value.user?.let {
                LearningPreferences(it.preferredLanguage, it.timezone, it.uiLocale, it.explanationLocale)
            } ?: ProfileUiState().preferences)
        refreshData()
        reminders.schedule(id, state.value.reminder)
    }
    fun name(value: String) { mutableState.value = state.value.copy(name = value, nameError = null) }
    fun theme(value: AppTheme) { mutableState.value = state.value.copy(theme = value) }
    fun reminder(value: ReminderSettings) { mutableState.value = state.value.copy(reminder = value) }
    fun preferences(value: LearningPreferences) { mutableState.value = state.value.copy(preferences = value, preferencesError = null) }
    fun navigated() { mutableState.value = state.value.copy(destination = null) }
    fun load() = submit {
        val user = profile.load()
        currentCoroutineContext().ensureActive()
        mutableState.value = state.value.copy(name = user.displayName,
            preferences = LearningPreferences(user.preferredLanguage, user.timezone, user.uiLocale, user.explanationLocale))
    }
    fun savePreferences() {
        val value = state.value.preferences.copy(
            preferredLanguage = state.value.preferences.preferredLanguage ?: learningLanguageCode(null),
            timezone = state.value.preferences.timezone.trim())
        val validZone = value.timezone in ZoneId.getAvailableZoneIds()
        val valid = (value.preferredLanguage == null || value.preferredLanguage in listOf("en", "zh")) &&
            value.uiLocale in listOf("vi", "en", "zh") && value.explanationLocale in listOf("vi", "en", "zh")
        if (!validZone || !valid) {
            mutableState.value = state.value.copy(preferencesError = "Chọn ngôn ngữ hợp lệ và múi giờ IANA, ví dụ Asia/Ho_Chi_Minh.")
            return
        }
        submit {
            val user = profile.savePreferences(value)
            currentCoroutineContext().ensureActive()
            mutableState.value = state.value.copy(preferences = LearningPreferences(user.preferredLanguage, user.timezone, user.uiLocale, user.explanationLocale),
                destination = ProfileRoutes.ProfileHome, message = "Đã lưu tùy chọn học.")
        }
    }
    fun saveName() {
        val error = nameError(state.value.name)
        mutableState.value = state.value.copy(nameError = error)
        if (error != null) return
        val name = state.value.name
        submit { profile.saveName(name); mutableState.value = state.value.copy(message = "Đã lưu tên hiển thị.", destination = ProfileRoutes.ProfileHome) }
    }
    fun applyTheme() = submit {
        settings.setTheme(state.value.theme)
        mutableState.value = state.value.copy(destination = ProfileRoutes.ProfileHome, message = "Đã lưu giao diện.")
    }
    fun saveReminder() {
        val reminder = state.value.reminder
        if (listOf(reminder.time, reminder.quietStart, reminder.quietEnd).any { !it.matches(Regex("[0-9]{2}:[0-9]{2}")) || runCatching { LocalTime.parse(it) }.isFailure }) {
            mutableState.value = state.value.copy(error = "Nhập giờ theo dạng HH:mm, ví dụ 19:00."); return
        }
        submit {
            val id = userId ?: return@submit
            settings.saveReminder(id, reminder)
            reminders.schedule(id, reminder)
            mutableState.value = state.value.copy(message = if (reminder.enabled && !reminders.hasPermission())
                "Đã lưu. Hãy cho phép thông báo để nhận nhắc học." else "Đã lưu cài đặt nhắc học.")
        }
    }
    fun permissionsChanged() { userId?.let { reminders.schedule(it, settings.reminder(it)) } }
    fun refreshData() {
        val id = userId ?: return
        accountScope.launch {
            try {
                val info = withContext(Dispatchers.IO) { localData.info(id) }
                if (userId == id) mutableState.value = state.value.copy(data = info)
            } catch (error: Exception) { if (error is CancellationException) throw error; mutableState.value = state.value.copy(error = errorMessage(error)) }
        }
    }
    fun beginClearData() { mutableState.value = state.value.copy(localDataCleared = false) }
    fun clearData() = submit {
        val id = userId ?: return@submit
        withContext(Dispatchers.IO) { localData.clear(id) }
        mutableState.value = state.value.copy(data = LocalDataInfo(), localDataCleared = true, message = "Đã xóa dữ liệu học trên thiết bị.")
    }
    fun linkGoogle(getToken: suspend () -> String?) = submit {
        getToken()?.let { profile.linkGoogle(it); mutableState.value = state.value.copy(message = "Đã liên kết Google.") }
    }
    // Revocation must finish even though clear() switches the UI to the guest account immediately.
    fun logout(clearGoogle: suspend () -> Unit) = submit(accountBound = false) {
        val revoked = session.logout()
        try { clearGoogle() } catch (error: Exception) { if (error is CancellationException) throw error }
        if (session.state.value.user == null) mutableState.value = state.value.copy(destination = AuthRoutes.Welcome, message = if (revoked) "Đã đăng xuất." else
            "Đã đăng xuất trên thiết bị. Chưa xác nhận thu hồi phiên trên máy chủ.")
    }
    /** On failure the account stays signed in here and the error is shown; nothing is revoked half-way. */
    fun logoutAll(clearGoogle: suspend () -> Unit) = submit(accountBound = false) {
        session.logoutAll()
        try { clearGoogle() } catch (error: Exception) { if (error is CancellationException) throw error }
        mutableState.value = state.value.copy(destination = AuthRoutes.Login, message = "Đã đăng xuất khỏi mọi thiết bị.")
    }
    /**
     * Confirms with [password], or with a fresh Google ID token from [googleToken] when the password
     * is null. Local data goes only after the backend confirms; a cancelled Google picker sends nothing.
     */
    fun deleteAccount(password: String?, googleToken: suspend () -> String?, clearGoogle: suspend () -> Unit) {
        val owner = userId ?: return
        if (password != null && AccountValidator.loginPassword(password) != null) {
            mutableState.value = state.value.copy(error = AccountValidator.loginPassword(password)?.message())
            return
        }
        submit(accountBound = false) {
            if (password != null) profile.deleteAccount(password = password)
            else profile.deleteAccount(idToken = googleToken() ?: return@submit)
            try { clearGoogle() } catch (error: Exception) { if (error is CancellationException) throw error }
            settings.markPasswordless(owner, false)
            mutableState.value = state.value.copy(destination = AuthRoutes.Welcome, message = "Đã xóa tài khoản và dữ liệu học trên thiết bị này.")
        }
    }
    private fun submit(accountBound: Boolean = true, block: suspend () -> Unit) {
        if (state.value.busy) return
        val owner = userId
        mutableState.value = state.value.copy(busy = true, error = null, message = null)
        (if (accountBound) accountScope else viewModelScope).launch {
            try { block() } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (owner == userId) mutableState.value = state.value.copy(error = errorMessage(error))
            } finally { if (owner == userId) mutableState.value = state.value.copy(busy = false) }
        }
    }
}
