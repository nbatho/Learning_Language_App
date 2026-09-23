package com.example.languagelearning.feature.lesson.screens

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
 * LESSON-04 / Câu trả lời đã chọn / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14958
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun SelectedAnswerScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.lesson_04_001), onClick = { /* TO-DO: Nộp câu trả lời */ actions.perform("LESSON-04:CTA") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(R.string.lesson_04_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.lesson_04_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.lesson_04_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 12, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.lesson_04_005), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold)
            StudyAudio(onPlay = { /* TO-DO: Play the lesson audio. */ actions.perform("LESSON-04:play_audio") })
            StudyText(stringResource(R.string.lesson_04_006), modifier = Modifier.fillMaxWidth())
            StudyText(stringResource(R.string.lesson_04_007), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Primary, onClick = { /* TO-DO: Đã chọn · A Xin chào */ actions.perform("LESSON-04:Form/Choice") }) {
            StudyText(stringResource(R.string.lesson_04_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
            StudyText(stringResource(R.string.lesson_04_009), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Muted, onClick = { /* TO-DO: B Tạm biệt */ actions.perform("LESSON-04:Form/Choice") }) {
            StudyText(stringResource(R.string.lesson_04_010), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.lesson_04_011), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, border = StudyColor.Muted, onClick = { /* TO-DO: C Cảm ơn */ actions.perform("LESSON-04:Form/Choice") }) {
            StudyText(stringResource(R.string.lesson_04_012), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.lesson_04_013), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.lesson_04_014), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
            StudyText(stringResource(R.string.lesson_04_015), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.lesson_04_016), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SelectedAnswerScreenPreview() {
    StudyChineseTheme { SelectedAnswerScreen() }
}
