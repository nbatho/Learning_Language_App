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
 * REVIEW-01 / Đến lúc ôn lại / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-15262
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun ReviewHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.review_01_001), onClick = { actions.navigate("REVIEW-02") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.review_01_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.redesign_review_title), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 40, weight = FontWeight.ExtraBold)
            StudyText(stringResource(R.string.review_01_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Outline, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 24) {
            StudyText(stringResource(R.string.review_01_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.redesign_review_count), modifier = Modifier.fillMaxWidth(), size = 32, lineHeight = 45, weight = FontWeight.ExtraBold)
            StudyText(stringResource(R.string.redesign_review_description), modifier = Modifier.fillMaxWidth(), size = 15, lineHeight = 21, weight = FontWeight.Bold, color = StudyColor.Muted)
        }
        StudyButton(stringResource(R.string.redesign_review_filter), onClick = { actions.navigate("REVIEW-05") }, background = StudyColor.Surface, foreground = StudyColor.Heading, align = TextAlign.Start)
        StudyButton(stringResource(R.string.redesign_review_decks), onClick = { actions.navigate("REVIEW-07") }, background = StudyColor.Surface, foreground = StudyColor.Heading, align = TextAlign.Start)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ReviewHomeScreenPreview() {
    StudyChineseTheme { ReviewHomeScreen() }
}
