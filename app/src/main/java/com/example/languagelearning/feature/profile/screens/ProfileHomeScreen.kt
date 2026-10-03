package com.example.languagelearning.feature.profile.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.feature.profile.ProfileUiState
import com.example.languagelearning.core.preferences.AppTheme

/** Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17790 */
@Composable
fun ProfileHomeScreen(actions: ScreenActions = ScreenActions.Preview,
    user: User = User("preview", "Minh An", "an@example.com"), state: ProfileUiState = ProfileUiState()) {
    StudyScreen(gap = 8) {
        StudyHeader(stringResource(R.string.profile_01_001), stringResource(R.string.redesign_profile_title),
            stringResource(R.string.redesign_profile_subtitle), boldSubtitle = true)
        StudyPanel(radius = 0, gap = 4, horizontalPadding = 0, verticalPadding = 12,
            onClick = { actions.navigate("PROFILE-02") }) {
            StudyText(user.displayName, size = 20, lineHeight = 28, weight = FontWeight.ExtraBold)
            StudyText("${user.email} · Sửa tên", size = 12, lineHeight = 17, color = StudyColor.Muted)
        }
        OperationStatus(state.error, state.message)
        StudyNavigationRow(stringResource(R.string.redesign_progress_title), stringResource(R.string.redesign_progress_description),
            onClick = { actions.navigate("PROGRESS-01") })
        StudyNavigationRow(stringResource(R.string.redesign_plan_title), stringResource(R.string.redesign_plan_description),
            onClick = { actions.navigate("PLAN-05") })
        val theme = when (state.theme) { AppTheme.System -> "Theo hệ thống"; AppTheme.Light -> "Sáng"; AppTheme.Dark -> "Tối" }
        StudyButton("Giao diện · $theme", onClick = { actions.navigate("PROFILE-06") }, background = StudyColor.Surface, foreground = StudyColor.Heading, align = TextAlign.Start)
        StudyButton(stringResource(R.string.profile_01_008), onClick = { actions.navigate("PROFILE-03") }, background = StudyColor.Surface, foreground = StudyColor.Heading, align = TextAlign.Start)
        StudyButton(stringResource(R.string.profile_01_009), onClick = { actions.navigate("PROFILE-05") }, background = StudyColor.Surface, foreground = StudyColor.Heading, align = TextAlign.Start)
        // Confirm before revoking the session and clearing account data.
        StudyButton(stringResource(R.string.profile_01_011), onClick = { actions.navigate("PROFILE-07") }, background = StudyColor.Surface, foreground = StudyColor.Error, align = TextAlign.Start)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProfileHomeScreenPreview() {
    StudyChineseTheme { ProfileHomeScreen() }
}
