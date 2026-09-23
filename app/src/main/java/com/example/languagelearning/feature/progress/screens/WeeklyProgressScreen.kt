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
 * PROGRESS-01 / Nhìn lại một tuần / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17331
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun WeeklyProgressScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.progress_01_001), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.progress_01_002), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.progress_01_003), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.progress_01_004), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.progress_01_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
            WeeklyChart(days = listOf(stringResource(R.string.progress_01_006), stringResource(R.string.progress_01_007), stringResource(R.string.progress_01_008), stringResource(R.string.progress_01_009), stringResource(R.string.progress_01_010), stringResource(R.string.progress_01_011), stringResource(R.string.progress_01_012)), minutes = listOf(12, 18, 9, 26, 16, 22, 14))
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.progress_01_013), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.progress_01_014), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.progress_01_015), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Transparent, radius = 0, gap = 0, horizontalPadding = 0, verticalPadding = 0) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_016), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold)
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_017), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold, align = TextAlign.End)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_018), modifier = Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_019), modifier = Modifier.fillMaxWidth(), align = TextAlign.End)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_020), modifier = Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_021), modifier = Modifier.fillMaxWidth(), align = TextAlign.End)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_022), modifier = Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_023), modifier = Modifier.fillMaxWidth(), align = TextAlign.End)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_024), modifier = Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_025), modifier = Modifier.fillMaxWidth(), align = TextAlign.End)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_026), modifier = Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_027), modifier = Modifier.fillMaxWidth(), align = TextAlign.End)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_028), modifier = Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_029), modifier = Modifier.fillMaxWidth(), align = TextAlign.End)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_030), modifier = Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.progress_01_031), modifier = Modifier.fillMaxWidth(), align = TextAlign.End)
                }
            }
        }
        StudyButton(stringResource(R.string.progress_01_032), onClick = { actions.navigate("PROGRESS-02") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.progress_01_033), onClick = { actions.navigate("COURSE-05") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun WeeklyProgressScreenPreview() {
    StudyChineseTheme { WeeklyProgressScreen() }
}
