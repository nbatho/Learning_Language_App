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

enum class FlashcardFace { Front, Back }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Front: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-15275
 * Back: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-15287
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun FlashcardScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: FlashcardFace = FlashcardFace.Front,
) {
    val isFront = state == FlashcardFace.Front
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (state) {
                FlashcardFace.Front -> {
                    StudyButton(stringResource(R.string.review_02_001), onClick = { actions.navigate("REVIEW-03") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
                }
                FlashcardFace.Back -> {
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
            }
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(if (isFront) R.string.review_02_002 else R.string.review_03_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isFront) R.string.review_02_003 else R.string.review_03_006), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isFront) R.string.review_02_004 else R.string.review_03_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 12, horizontalPadding = 24, verticalPadding = 24) {
            StudyText(stringResource(if (isFront) R.string.review_02_005 else R.string.review_03_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isFront) R.string.review_02_006 else R.string.review_03_009), modifier = Modifier.fillMaxWidth(), size = 48, lineHeight = 64, weight = FontWeight.Medium)
            StudyText(stringResource(if (isFront) R.string.review_02_007 else R.string.review_03_010), modifier = Modifier.fillMaxWidth(), size = 18, lineHeight = 28, color = StudyColor.Muted)
            StudyText(stringResource(if (isFront) R.string.review_02_008 else R.string.review_03_011), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = if (isFront) StudyColor.Subtle else StudyColor.Surface, radius = 12, gap = if (isFront) 12 else 8, horizontalPadding = 16, verticalPadding = 16) {
            when (state) {
                FlashcardFace.Front -> {
                    StudyText(stringResource(R.string.review_02_009), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold)
                    StudyAudio(onPlay = { actions.perform("REVIEW-02:play_audio") })
                    StudyText(stringResource(R.string.review_02_010), modifier = Modifier.fillMaxWidth())
                    StudyText(stringResource(R.string.review_02_011), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
                }
                FlashcardFace.Back -> {
                    StudyText(stringResource(R.string.review_03_012), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.review_03_013), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.review_03_014), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun FlashcardScreenFrontPreview() {
    StudyChineseTheme { FlashcardScreen(state = FlashcardFace.Front) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun FlashcardScreenBackPreview() {
    StudyChineseTheme { FlashcardScreen(state = FlashcardFace.Back) }
}
