package com.example.languagelearning.feature.profile.screens

import androidx.compose.ui.res.stringResource
import com.example.languagelearning.R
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
        V2TopBar(stringResource(R.string.ui_cai_dat), "Nhắc học và giờ yên lặng", actions.back)
        RequestStatus(state.loading, state.error, "Tải lại", viewModel::reload)
        if (state.saved) OperationStatus(null, "Đã lưu cài đặt thông báo.")
        if (configured) StudyNavigationRow(stringResource(R.string.ui_quyen_thong_bao), if (permission) "Đã bật trên thiết bị" else "Chưa bật trên thiết bị", onPermission)
        else StudyText(stringResource(R.string.ui_ban_cai_nay_chua_duoc_cau_hinh_de_nhan_thong_bao_day), color = StudyColor.Muted)
        state.preferences?.let { value ->
            var enabled by rememberSaveable(value.version) { mutableStateOf(value.enabled) }
            var zone by rememberSaveable(value.version) { mutableStateOf(value.timezone) }
            var start by rememberSaveable(value.version) { mutableStateOf(value.quietStart) }
            var end by rememberSaveable(value.version) { mutableStateOf(value.quietEnd) }
            var lead by rememberSaveable(value.version) { mutableStateOf(value.reminderLeadMinutes) }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StudyText(stringResource(R.string.ui_nhac_theo_lich_hoc), Modifier.weight(1f))
                Switch(enabled, { enabled = it }, enabled = !state.loading)
            }
            StudyField(stringResource(R.string.personal_timezone), "Asia/Ho_Chi_Minh", "", zone, { zone = it }, enabled = !state.loading)
            StudyField(stringResource(R.string.ui_bat_dau_gio_yen_lang), "22:00", "", start, { start = it }, enabled = !state.loading)
            StudyField(stringResource(R.string.ui_ket_thuc_gio_yen_lang), "07:00", "Nhập hai giờ giống nhau để tắt giờ yên lặng.", end, { end = it }, enabled = !state.loading)
            StudyText(stringResource(R.string.ui_nhac_truoc_gio_hoc))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                REMINDER_LEADS.forEach { minutes ->
                    FilterChip(selected = lead == minutes, onClick = { lead = minutes }, enabled = !state.loading,
                        label = { StudyText(if (minutes == 0) "Đúng giờ" else "$minutes phút", size = 14) })
                }
            }
            StudyText(stringResource(R.string.ui_ap_dung_ca_cho_cac_nhac_da_len_lich_nhung_chua_gui), size = 13, color = StudyColor.Muted)
            StudyButton(stringResource(R.string.profile_03_001), {
                viewModel.save(UpdateNotificationPreferencesCommand(enabled, zone, start.trim(), end.trim(), lead))
            }, enabled = !state.loading)
            StudyText(stringResource(R.string.ui_lich_su_nhac_hoc), size = 20)
            if (!state.loading && state.error == null && state.events.isEmpty()) StudyText(stringResource(R.string.ui_chua_co_thong_bao_trong_lich_su))
            val format = runCatching { DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.of(value.timezone)) }.getOrNull()
            state.events.forEach { event ->
                val time = runCatching { format?.format(Instant.parse(event.scheduledAt)) }.getOrNull() ?: "—"
                StudyText("$time · ${eventStatus(event.status)}")
            }
            if (state.cursor != null) StudyButton(stringResource(R.string.grammar_load_more), viewModel::loadMore, enabled = !state.loading)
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
