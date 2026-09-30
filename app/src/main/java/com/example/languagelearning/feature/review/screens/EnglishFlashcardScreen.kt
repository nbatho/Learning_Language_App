package com.example.languagelearning.feature.review.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

enum class EnglishFlashcardFace { Front, Back }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Front: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-15339
 * Back: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-15364
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun EnglishFlashcardScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: EnglishFlashcardFace = EnglishFlashcardFace.Front,
) {
    val isFront = state == EnglishFlashcardFace.Front
    val footer: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.review_06_001), onClick = { actions.navigate("REVIEW-08") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }
    StudyScreen(gap = 16, footer = if (isFront) footer else null) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(if (isFront) R.string.review_06_002 else R.string.review_08_001), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isFront) R.string.review_06_003 else R.string.review_08_002), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isFront) R.string.review_06_004 else R.string.review_08_003), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(if (isFront) R.string.review_06_005 else R.string.review_08_004), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isFront) R.string.review_06_006 else R.string.review_08_005), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(if (isFront) R.string.review_06_007 else R.string.review_08_006), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        when (state) {
            EnglishFlashcardFace.Front -> {
                StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 12, horizontalPadding = 16, verticalPadding = 16) {
                    StudyText(stringResource(R.string.review_06_008), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold)
                    StudyAudio(onPlay = { actions.perform("REVIEW-06:play_audio") })
                    StudyText(stringResource(R.string.review_06_009), modifier = Modifier.fillMaxWidth())
                    StudyText(stringResource(R.string.review_06_010), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
                }
            }
            EnglishFlashcardFace.Back -> {
                StudyButton(stringResource(R.string.review_08_007), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
                StudyButton(stringResource(R.string.review_08_008), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
                StudyButton(stringResource(R.string.review_08_009), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
                StudyButton(stringResource(R.string.review_08_010), onClick = { actions.navigate("REVIEW-04") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EnglishFlashcardScreenFrontPreview() {
    StudyChineseTheme { EnglishFlashcardScreen(state = EnglishFlashcardFace.Front) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EnglishFlashcardScreenBackPreview() {
    StudyChineseTheme { EnglishFlashcardScreen(state = EnglishFlashcardFace.Back) }
}
