package com.example.languagelearning.feature.review.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

enum class EnglishFlashcardFace { Front, Back }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Front: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5342
 * Back: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=271-3279
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun EnglishFlashcardScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: EnglishFlashcardFace = EnglishFlashcardFace.Front,
) {
    V2Screen(if (state == EnglishFlashcardFace.Front) "REVIEW-06" else "REVIEW-08", actions)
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
