package com.example.languagelearning.feature.home.screens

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
 * HOME-01 / Chào buổi sáng, An / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=10-694
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun HomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16) {
        StudyPanel(color = StudyColor.Background, radius = 16, gap = 12, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.home_01_001), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.home_01_002), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 36, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.home_01_003), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 16, gap = 4, horizontalPadding = 12, verticalPadding = 12) {
            StudyText(stringResource(R.string.home_01_004), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.home_01_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 16, gap = 12, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.home_01_006), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold)
            StudyProgress(0.64f)
            StudyText(stringResource(R.string.home_01_007), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Primary, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16, onClick = { actions.navigate("LESSON-02") }) {
            StudyText(stringResource(R.string.home_01_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.OnPrimary)
            StudyText(stringResource(R.string.home_01_009), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold, color = StudyColor.OnPrimary)
            StudyText(stringResource(R.string.home_01_010), modifier = Modifier.fillMaxWidth(), color = StudyColor.OnPrimary)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.home_01_011), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold, color = StudyColor.Primary, align = TextAlign.Center)
        }
        StudyPanel(color = StudyColor.Transparent, radius = 0, gap = 4, horizontalPadding = 0, verticalPadding = 12, onClick = { actions.navigate("REVIEW-01") }) {
            StudyText(stringResource(R.string.home_01_012), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.home_01_013), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Transparent, radius = 0, gap = 4, horizontalPadding = 0, verticalPadding = 12, onClick = { actions.navigate("PLAN-01") }) {
            StudyText(stringResource(R.string.home_01_014), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.home_01_015), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
        }
        StudyButton(stringResource(R.string.home_01_016), onClick = { actions.navigate("PROGRESS-01") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.home_01_017), onClick = { actions.navigate("COMMUNITY-01") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun HomeScreenPreview() {
    StudyChineseTheme { HomeScreen() }
}
