package com.example.languagelearning.feature.review.screens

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
 * REVIEW-03 / Bạn nhớ đến đâu? / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=11-1022
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun FlashcardBackScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyButton(stringResource(R.string.review_03_001), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Surface, foreground = StudyColor.Text, border = StudyColor.Muted)
                }
                Box(Modifier.weight(1f)) {
                    StudyButton(stringResource(R.string.review_03_002), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Surface, foreground = StudyColor.Text, border = StudyColor.Muted)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) {
                    StudyButton(stringResource(R.string.review_03_003), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Surface, foreground = StudyColor.Text, border = StudyColor.Muted)
                }
                Box(Modifier.weight(1f)) {
                    StudyButton(stringResource(R.string.review_03_004), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Surface, foreground = StudyColor.Text, border = StudyColor.Muted)
                }
            }
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 16, gap = 12, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(R.string.review_03_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.review_03_006), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 36, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.review_03_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 12, horizontalPadding = 24, verticalPadding = 24) {
            StudyText(stringResource(R.string.review_03_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.review_03_009), modifier = Modifier.fillMaxWidth(), size = 48, lineHeight = 64, weight = FontWeight.Medium)
            StudyText(stringResource(R.string.review_03_010), modifier = Modifier.fillMaxWidth(), size = 18, lineHeight = 28, color = StudyColor.Muted)
            StudyText(stringResource(R.string.review_03_011), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.review_03_012), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.review_03_013), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.review_03_014), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun FlashcardBackScreenPreview() {
    StudyChineseTheme { FlashcardBackScreen() }
}
