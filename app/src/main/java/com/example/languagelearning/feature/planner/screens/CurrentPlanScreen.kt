package com.example.languagelearning.feature.planner.screens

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
 * PLAN-05 / Kế hoạch của bạn / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17100
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun CurrentPlanScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.plan_05_001), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.plan_05_002), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.plan_05_003), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, onClick = { actions.navigate("LESSON-02") }) {
            StudyText(stringResource(R.string.plan_05_004), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.plan_05_005), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.plan_05_006), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, onClick = { actions.navigate("PLAN-07") }) {
            StudyText(stringResource(R.string.plan_05_007), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.plan_05_008), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.plan_05_009), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyButton(stringResource(R.string.plan_05_010), onClick = { actions.navigate("PLAN-02") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.plan_05_011), onClick = { actions.navigate("PROFILE-03") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.plan_05_012), onClick = { /* TO-DO: Tạm dừng kế hoạch */ actions.perform("PLAN-05:link:PLAN-08") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CurrentPlanScreenPreview() {
    StudyChineseTheme { CurrentPlanScreen() }
}
