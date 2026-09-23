package com.example.languagelearning.feature.practice.screens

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
 * PRACTICE-11 / Tìm cặp phù hợp / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-16226
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun MatchingGameScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.practice_11_001), onClick = { actions.navigate("PRACTICE-18") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(R.string.practice_11_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.practice_11_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.practice_11_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Muted, onClick = { /* TO-DO: Từ 1 nǐ hǎo */ actions.perform("PRACTICE-11:link:PRACTICE-11") }) {
            StudyText(stringResource(R.string.practice_11_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.practice_11_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Muted, onClick = { /* TO-DO: Nghĩa a xin chào */ actions.perform("PRACTICE-11:link:PRACTICE-11") }) {
            StudyText(stringResource(R.string.practice_11_007), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.practice_11_008), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Muted, onClick = { /* TO-DO: Từ 2 xièxie */ actions.perform("PRACTICE-11:link:PRACTICE-11") }) {
            StudyText(stringResource(R.string.practice_11_009), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.practice_11_010), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Muted, onClick = { /* TO-DO: Nghĩa b cảm ơn */ actions.perform("PRACTICE-11:link:PRACTICE-11") }) {
            StudyText(stringResource(R.string.practice_11_011), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.practice_11_012), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun MatchingGameScreenPreview() {
    StudyChineseTheme { MatchingGameScreen() }
}
