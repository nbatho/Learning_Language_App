package com.example.languagelearning.feature.review.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

enum class FlashcardFace { Front, Back }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Front: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=271-3176
 * Back: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=271-3221
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun FlashcardScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: FlashcardFace = FlashcardFace.Front,
) {
    V2Screen(if (state == FlashcardFace.Front) "REVIEW-02" else "REVIEW-03", actions)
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
