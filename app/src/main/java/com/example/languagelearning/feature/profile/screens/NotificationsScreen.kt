package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import androidx.compose.material3.Switch
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardType
import com.example.languagelearning.feature.profile.ProfileUiState
import com.example.languagelearning.core.preferences.ReminderSettings

/**
 * PROFILE-03 / Nhắc học vừa đủ / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17819
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun NotificationsScreen(actions: ScreenActions = ScreenActions.Preview, state: ProfileUiState = ProfileUiState(),
    permission: Boolean = false, onReminder: (ReminderSettings) -> Unit = {},
    onSave: () -> Unit = { actions.perform("PROFILE-03:CTA") }, onPermission: () -> Unit = {}) {
    StudyScreen(gap = 16, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(if (state.busy) "Đang lưu…" else stringResource(R.string.profile_03_001), onClick = onSave, enabled = !state.busy)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(R.string.profile_03_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.profile_03_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.profile_03_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        OperationStatus(state.error, state.message)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            StudyText("Nhắc học hằng ngày")
            Switch(checked = state.reminder.enabled, enabled = !state.busy, onCheckedChange = {
                onReminder(state.reminder.copy(enabled = it))
                if (it && !permission) onPermission()
            })
        }
        StudyField("Giờ nhắc", "19:00", "Theo múi giờ thiết bị; thời điểm phát có thể bị Android trì hoãn.", state.reminder.time,
            { onReminder(state.reminder.copy(time = it)) }, enabled = !state.busy, keyboardType = KeyboardType.Text)
        StudyField("Bắt đầu giờ yên lặng", "22:00", "", state.reminder.quietStart,
            { onReminder(state.reminder.copy(quietStart = it)) }, enabled = !state.busy)
        StudyField("Kết thúc giờ yên lặng", "07:00", "Giờ nhắc trong khoảng yên lặng được chuyển đến cuối khoảng này.", state.reminder.quietEnd,
            { onReminder(state.reminder.copy(quietEnd = it)) }, enabled = !state.busy)
        StudyButton(if (permission) "Thông báo đã được cho phép" else "Cho phép thông báo", onClick = onPermission,
            enabled = !state.busy, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun NotificationsScreenPreview() {
    StudyChineseTheme { NotificationsScreen() }
}
