package com.example.languagelearning.feature.progress.screens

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
import com.example.languagelearning.feature.progress.components.WeeklyChart

/**
 * PROGRESS-02 / Nhìn lại tháng này / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17356
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun MonthlyProgressScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.progress_02_001), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.progress_02_002), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.progress_02_003), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.progress_02_004), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.progress_02_005), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.progress_02_006), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Transparent, radius = 0, gap = 0, horizontalPadding = 0, verticalPadding = 0) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_02_007), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold)
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_02_008), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold, align = TextAlign.End)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_02_009), modifier = Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_02_010), modifier = Modifier.fillMaxWidth(), align = TextAlign.End)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_02_011), modifier = Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_02_012), modifier = Modifier.fillMaxWidth(), align = TextAlign.End)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_02_013), modifier = Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_02_014), modifier = Modifier.fillMaxWidth(), align = TextAlign.End)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_02_015), modifier = Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_02_016), modifier = Modifier.fillMaxWidth(), align = TextAlign.End)
                }
            }
        }
        StudyText(stringResource(R.string.progress_02_017), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
        StudyButton(stringResource(R.string.progress_02_018), onClick = { actions.navigate("PROGRESS-01") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun MonthlyProgressScreenPreview() {
    StudyChineseTheme { MonthlyProgressScreen() }
}
