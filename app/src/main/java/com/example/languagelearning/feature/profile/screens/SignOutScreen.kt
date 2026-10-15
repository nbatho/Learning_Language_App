package com.example.languagelearning.feature.profile.screens

import com.example.languagelearning.core.ui.v2.*

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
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
import com.example.languagelearning.feature.profile.ProfileUiState

/**
 * PROFILE-07 / Đăng xuất tài khoản? / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-9051
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun SignOutScreen(actions: ScreenActions = ScreenActions.Preview, state: ProfileUiState = ProfileUiState(),
    onLogout: () -> Unit = { actions.perform("PROFILE-07:CTA") }) {
    V2Screen("PROFILE-07", actions, V2Bindings(
        handlers = mapOf("CTA / Đăng xuất" to onLogout),
        texts = mapOf("2 nháp, 3 bản ghi và dữ liệu cục bộ của tài khoản sẽ bị xóa khỏi thiết bị." to
            "${state.data.writingSessions} lượt luyện viết, ${state.data.files} tệp và cài đặt nhắc học của tài khoản sẽ bị xóa trên máy."),
        busy = state.busy, error = state.error, message = state.message,
    ))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SignOutScreenPreview() {
    StudyChineseTheme { SignOutScreen() }
}
