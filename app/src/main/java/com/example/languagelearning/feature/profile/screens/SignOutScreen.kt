package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.profile.ProfileUiState
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes

/** Đăng xuất tài khoản? */
@Composable
fun SignOutScreen(actions: ScreenActions = ScreenActions.Preview, state: ProfileUiState = ProfileUiState(),
    onLogout: () -> Unit = { actions.perform("PROFILE-07:CTA") }) {
    V2Screen(ProfileRoutes.SignOut, actions, V2Bindings(
        handlers = mapOf("CTA / Đăng xuất" to onLogout),
        texts = mapOf("2 nháp, 3 bản ghi và dữ liệu cục bộ của tài khoản sẽ bị xóa khỏi thiết bị." to
            "${state.data.writingSessions} lượt luyện viết, ${state.data.files} tệp và dữ liệu học của tài khoản sẽ bị xóa khỏi thiết bị."),
        busy = state.busy, error = state.error, message = state.message,
    ))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SignOutScreenPreview() {
    StudyChineseTheme { SignOutScreen() }
}
