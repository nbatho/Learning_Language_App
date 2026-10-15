package com.example.languagelearning.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.core.files.LocalDataInfo
import com.example.languagelearning.core.network.errorMessage
import com.example.languagelearning.core.preferences.*
import com.example.languagelearning.feature.auth.nameError
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalTime

data class ProfileUiState(
    val name: String = "", val busy: Boolean = false, val error: String? = null, val message: String? = null,
    val nameError: String? = null, val reminder: ReminderSettings = ReminderSettings(),
    val theme: AppTheme = AppTheme.System, val data: LocalDataInfo = LocalDataInfo(),
    val destination: String? = null,
)

class ProfileViewModel(private val container: AppContainer) : ViewModel() {
    private val mutableState = MutableStateFlow(ProfileUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    fun initialize(id: String?) {
        if (userId == id) return
        userId = id
        mutableState.value = ProfileUiState()
        if (id == null) return
        mutableState.value = ProfileUiState(name = container.session.state.value.user?.displayName.orEmpty(),
            reminder = container.settings.reminder(id), theme = container.settings.theme.value)
        refreshData()
        container.reminders.schedule(id, state.value.reminder)
    }
    fun name(value: String) { mutableState.value = state.value.copy(name = value, nameError = null) }
    fun theme(value: AppTheme) { mutableState.value = state.value.copy(theme = value) }
    fun reminder(value: ReminderSettings) { mutableState.value = state.value.copy(reminder = value) }
    fun navigated() { mutableState.value = state.value.copy(destination = null) }
    fun load() = submit {
        val user = container.profile.load()
        mutableState.value = state.value.copy(name = user.displayName)
    }
    fun saveName() {
        val error = nameError(state.value.name)
        mutableState.value = state.value.copy(nameError = error)
        if (error != null) return
        val name = state.value.name
        submit { container.profile.saveName(name); mutableState.value = state.value.copy(message = "Đã lưu tên hiển thị.", destination = "PROFILE-01") }
    }
    fun applyTheme() = submit {
        container.settings.setTheme(state.value.theme)
        mutableState.value = state.value.copy(destination = "PROFILE-01", message = "Đã lưu giao diện.")
    }
    fun saveReminder() {
        val reminder = state.value.reminder
        if (listOf(reminder.time, reminder.quietStart, reminder.quietEnd).any { !it.matches(Regex("[0-9]{2}:[0-9]{2}")) || runCatching { LocalTime.parse(it) }.isFailure }) {
            mutableState.value = state.value.copy(error = "Nhập giờ theo dạng HH:mm, ví dụ 19:00."); return
        }
        submit {
            val id = userId ?: return@submit
            container.settings.saveReminder(id, reminder)
            container.reminders.schedule(id, reminder)
            mutableState.value = state.value.copy(message = if (reminder.enabled && !container.reminders.hasPermission())
                "Đã lưu. Hãy cho phép thông báo để nhận nhắc học." else "Đã lưu cài đặt nhắc học.")
        }
    }
    fun permissionsChanged() { userId?.let { container.reminders.schedule(it, container.settings.reminder(it)) } }
    fun refreshData() {
        val id = userId ?: return
        viewModelScope.launch {
            try {
                val info = withContext(Dispatchers.IO) { container.localData.info(id) }
                if (userId == id) mutableState.value = state.value.copy(data = info)
            } catch (error: Exception) { if (error is CancellationException) throw error; mutableState.value = state.value.copy(error = errorMessage(error)) }
        }
    }
    fun clearData() = submit {
        val id = userId ?: return@submit
        withContext(Dispatchers.IO) { container.localData.clear(id) }
        mutableState.value = state.value.copy(data = LocalDataInfo(), destination = "PROFILE-09", message = "Đã xóa dữ liệu học trên thiết bị.")
    }
    fun linkGoogle(getToken: suspend () -> String?) = submit {
        getToken()?.let { container.profile.linkGoogle(it); mutableState.value = state.value.copy(message = "Đã liên kết Google.") }
    }
    fun logout(clearGoogle: suspend () -> Unit) = submit {
        val revoked = container.session.logout()
        try { clearGoogle() } catch (error: Exception) { if (error is CancellationException) throw error }
        if (container.session.state.value.user == null) mutableState.value = state.value.copy(destination = "AUTH-01", message = if (revoked) "Đã đăng xuất." else
            "Đã đăng xuất trên thiết bị. Chưa xác nhận thu hồi phiên trên máy chủ.")
    }
    private fun submit(block: suspend () -> Unit) {
        if (state.value.busy) return
        val owner = userId
        mutableState.value = state.value.copy(busy = true, error = null, message = null)
        viewModelScope.launch {
            try { block() } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (owner == userId) mutableState.value = state.value.copy(error = errorMessage(error))
            } finally { mutableState.value = state.value.copy(busy = false) }
        }
    }
}
