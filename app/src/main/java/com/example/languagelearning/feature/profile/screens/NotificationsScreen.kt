package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.preferences.ReminderSettings
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.profile.ProfileUiState
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes

/**
 * PROFILE-03 / Nhắc học vừa đủ / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8818
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun NotificationsScreen(actions: ScreenActions = ScreenActions.Preview, state: ProfileUiState = ProfileUiState(),
    permission: Boolean = false, onReminder: (ReminderSettings) -> Unit = {},
    onSave: () -> Unit = { actions.perform("PROFILE-03:CTA") }, onPermission: () -> Unit = {}) {
    var note by remember { mutableStateOf<String?>(null) }
    V2Screen(ProfileRoutes.Notifications, actions, V2Bindings(
        fields = mapOf("Giờ yên lặng" to V2Input("${state.reminder.quietStart} – ${state.reminder.quietEnd}", { value ->
            val times = value.split(Regex("\\s*[–—-]\\s*"), limit = 2)
            onReminder(state.reminder.copy(quietStart = times[0], quietEnd = times.getOrElse(1) { "" }))
        })),
        selected = mapOf("Option / Trước buổi học 10 phút" to false,
            "Option / Lúc 19:00 hằng ngày" to state.reminder.enabled, "Option / Không nhắc" to !state.reminder.enabled),
        handlers = mapOf("CTA / Lưu cài đặt" to onSave, "Row / Cho phép thông báo" to onPermission,
            "Option / Trước buổi học 10 phút" to { note = "Nhắc trước buổi học cần lịch học đã đồng bộ. Bạn có thể dùng nhắc hằng ngày." },
            "Option / Lúc 19:00 hằng ngày" to { onReminder(state.reminder.copy(enabled = true)); if (!permission) onPermission() },
            "Option / Không nhắc" to { onReminder(state.reminder.copy(enabled = false)) }),
        texts = mapOf("Chưa bật trên thiết bị" to if (permission) "Đã cho phép trên thiết bị" else "Chưa bật trên thiết bị",
            "Lúc 19:00 hằng ngày" to "Lúc ${state.reminder.time} hằng ngày"),
        busy = state.busy, error = state.error, message = state.message ?: note,
    ))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun NotificationsScreenPreview() {
    StudyChineseTheme { NotificationsScreen() }
}
