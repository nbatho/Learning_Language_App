package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Switch
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.REMINDER_LEADS
import com.example.languagelearning.domain.model.UpdateNotificationPreferencesCommand
import com.example.languagelearning.feature.profile.NotificationState
import com.example.languagelearning.feature.profile.NotificationViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
internal fun LiveNotificationsScreen(actions: ScreenActions, state: NotificationState, viewModel: NotificationViewModel,
    configured: Boolean, permission: Boolean, onPermission: () -> Unit) {
    StudyScreen {
        V2TopBar("Cài đặt", "Nhắc học và giờ yên lặng", actions.back)
        RequestStatus(state.loading, state.error, "Tải lại", viewModel::reload)
        if (state.saved) OperationStatus(null, "Đã lưu cài đặt thông báo.")
        if (configured) StudyNavigationRow("Quyền thông báo", if (permission) "Đã bật trên thiết bị" else "Chưa bật trên thiết bị", onPermission)
        else StudyText("Bản cài này chưa được cấu hình để nhận thông báo đẩy.", color = StudyColor.Muted)
        state.preferences?.let { value ->
            var enabled by rememberSaveable(value.version) { mutableStateOf(value.enabled) }
            var zone by rememberSaveable(value.version) { mutableStateOf(value.timezone) }
            var start by rememberSaveable(value.version) { mutableStateOf(value.quietStart) }
            var end by rememberSaveable(value.version) { mutableStateOf(value.quietEnd) }
            var lead by rememberSaveable(value.version) { mutableStateOf(value.reminderLeadMinutes) }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StudyText("Nhắc theo lịch học", Modifier.weight(1f))
                Switch(enabled, { enabled = it }, enabled = !state.loading)
            }
            StudyField("Múi giờ", "Asia/Ho_Chi_Minh", "", zone, { zone = it }, enabled = !state.loading)
            StudyField("Bắt đầu giờ yên lặng", "22:00", "", start, { start = it }, enabled = !state.loading)
            StudyField("Kết thúc giờ yên lặng", "07:00", "Nhập hai giờ giống nhau để tắt giờ yên lặng.", end, { end = it }, enabled = !state.loading)
            StudyText("Nhắc trước giờ học")
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                REMINDER_LEADS.forEach { minutes ->
                    FilterChip(selected = lead == minutes, onClick = { lead = minutes }, enabled = !state.loading,
                        label = { StudyText(if (minutes == 0) "Đúng giờ" else "$minutes phút", size = 14) })
                }
            }
            StudyText("Áp dụng cả cho các nhắc đã lên lịch nhưng chưa gửi.", size = 13, color = StudyColor.Muted)
            StudyButton("Lưu cài đặt", {
                viewModel.save(UpdateNotificationPreferencesCommand(enabled, zone, start.trim(), end.trim(), lead))
            }, enabled = !state.loading)
            StudyText("Lịch sử nhắc học", size = 20)
            if (!state.loading && state.error == null && state.events.isEmpty()) StudyText("Chưa có thông báo trong lịch sử.")
            val format = runCatching { DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.of(value.timezone)) }.getOrNull()
            state.events.forEach { event ->
                val time = runCatching { format?.format(Instant.parse(event.scheduledAt)) }.getOrNull() ?: "—"
                StudyText("$time · ${eventStatus(event.status)}")
            }
            if (state.cursor != null) StudyButton("Xem thêm", viewModel::loadMore, enabled = !state.loading)
        }
    }
}

private fun eventStatus(status: String) = when (status) {
    "pending" -> "Đang chờ gửi"
    "processing" -> "Đang gửi"
    "completed" -> "Đã chuyển tới Firebase"
    "failed" -> "Gửi thất bại"
    "cancelled" -> "Đã hủy do lịch thay đổi"
    "skipped" -> "Đã bỏ qua"
    else -> status
}
