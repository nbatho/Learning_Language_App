package com.example.languagelearning.feature.assessment.screens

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
 * TEST-01 / Kiểm tra & lịch sử / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=25-1240
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun AssessmentHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16) {
        StudyPanel(color = StudyColor.Background, radius = 16, gap = 12, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.test_01_001), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.test_01_002), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 36, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.test_01_003), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16, onClick = { actions.navigate("TEST-16") }) {
            StudyText(stringResource(R.string.test_01_004), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.test_01_005), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.test_01_006), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16, onClick = { actions.navigate("TEST-02") }) {
            StudyText(stringResource(R.string.test_01_007), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.test_01_008), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.test_01_009), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16, onClick = { actions.navigate("TEST-13") }) {
            StudyText(stringResource(R.string.test_01_010), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.test_01_011), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.test_01_012), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyButton(stringResource(R.string.test_01_013), onClick = { actions.navigate("PLAN-04") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun AssessmentHomeScreenPreview() {
    StudyChineseTheme { AssessmentHomeScreen() }
}
