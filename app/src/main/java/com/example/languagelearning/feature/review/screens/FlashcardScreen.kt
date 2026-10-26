package com.example.languagelearning.feature.review.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.review.navigation.ReviewRoutes

enum class FlashcardFace { Front, Back }
enum class ReviewLanguage { Chinese, English }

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
    language: ReviewLanguage = ReviewLanguage.Chinese,
) {
    V2Screen(flashcardRoute(language, state), actions)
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

internal fun flashcardRoute(language: ReviewLanguage, face: FlashcardFace): String = when (language) {
    ReviewLanguage.Chinese -> if (face == FlashcardFace.Front) ReviewRoutes.FlashcardFrontChinese else ReviewRoutes.FlashcardBackChinese
    ReviewLanguage.English -> if (face == FlashcardFace.Front) ReviewRoutes.FlashcardFrontEnglish else ReviewRoutes.FlashcardBackEnglish
}

/** Flipping a card is local UI state; Back leaves the card instead of undoing every flip. */
@Composable
internal fun FlashcardRoute(language: ReviewLanguage, initialFace: FlashcardFace, actions: ScreenActions) {
    var face by rememberSaveable(language, initialFace) { mutableStateOf(initialFace) }
    val cardActions = ScreenActions(
        navigate = { target ->
            when (target) {
                flashcardRoute(language, FlashcardFace.Front) -> face = FlashcardFace.Front
                flashcardRoute(language, FlashcardFace.Back) -> face = FlashcardFace.Back
                ReviewRoutes.ReviewHome -> actions.back()
                else -> actions.navigate(target)
            }
        }, back = actions.back, perform = actions.perform, replace = actions.replace,
    )
    FlashcardScreen(cardActions, face, language)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EnglishFlashcardFrontPreview() {
    StudyChineseTheme { FlashcardScreen(language = ReviewLanguage.English) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EnglishFlashcardBackPreview() {
    StudyChineseTheme { FlashcardScreen(state = FlashcardFace.Back, language = ReviewLanguage.English) }
}
