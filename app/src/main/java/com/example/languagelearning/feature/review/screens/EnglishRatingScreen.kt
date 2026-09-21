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
 * REVIEW-08 / How well did you remember? / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=11-1266
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun EnglishRatingScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16) {
        StudyPanel(color = StudyColor.Background, radius = 16, gap = 12, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(R.string.review_08_001), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.review_08_002), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 36, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.review_08_003), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(R.string.review_08_004), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.review_08_005), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.review_08_006), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyButton(stringResource(R.string.review_08_007), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.review_08_008), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.review_08_009), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        StudyButton(stringResource(R.string.review_08_010), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EnglishRatingScreenPreview() {
    StudyChineseTheme { EnglishRatingScreen() }
}
