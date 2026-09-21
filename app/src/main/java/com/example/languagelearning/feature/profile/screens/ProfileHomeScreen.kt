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

/**
 * PROFILE-01 / Góc học tập của An / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=27-2216
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun ProfileHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 8) {
        StudyPanel(color = StudyColor.Background, radius = 16, gap = 12, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.profile_01_001), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.profile_01_002), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 36, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.profile_01_003), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Transparent, radius = 0, gap = 4, horizontalPadding = 0, verticalPadding = 12, onClick = { actions.navigate("PROFILE-02") }) {
            StudyText(stringResource(R.string.profile_01_004), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.profile_01_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
        }
        StudyButton(stringResource(R.string.profile_01_006), onClick = { actions.navigate("COURSE-05") }, background = StudyColor.Transparent, foreground = StudyColor.Text, align = TextAlign.Start)
        StudyButton(stringResource(R.string.profile_01_007), onClick = { actions.navigate("PROFILE-06") }, background = StudyColor.Transparent, foreground = StudyColor.Text, align = TextAlign.Start)
        StudyButton(stringResource(R.string.profile_01_008), onClick = { actions.navigate("PROFILE-03") }, background = StudyColor.Transparent, foreground = StudyColor.Text, align = TextAlign.Start)
        StudyButton(stringResource(R.string.profile_01_009), onClick = { actions.navigate("PROFILE-05") }, background = StudyColor.Transparent, foreground = StudyColor.Text, align = TextAlign.Start)
        StudyButton(stringResource(R.string.profile_01_010), onClick = { actions.navigate("COMMUNITY-01") }, background = StudyColor.Transparent, foreground = StudyColor.Text, align = TextAlign.Start)
        StudyButton(stringResource(R.string.profile_01_011), onClick = { /* TO-DO: Đăng xuất */ actions.perform("PROFILE-01:link:PROFILE-07") }, background = StudyColor.Transparent, foreground = StudyColor.Text, align = TextAlign.Start)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ProfileHomeScreenPreview() {
    StudyChineseTheme { ProfileHomeScreen() }
}
