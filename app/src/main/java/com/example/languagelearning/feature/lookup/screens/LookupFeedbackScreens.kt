package com.example.languagelearning.feature.lookup.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes

enum class AddedCardLanguage { Chinese, English }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Chinese: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=292-6170
 * English: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=292-6376
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun CardAddedScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: AddedCardLanguage = AddedCardLanguage.Chinese,
) {
    V2Screen(if (state == AddedCardLanguage.Chinese) LookupRoutes.CardAddedChinese else LookupRoutes.CardAddedEnglish, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CardAddedScreenChinesePreview() {
    StudyChineseTheme { CardAddedScreen(state = AddedCardLanguage.Chinese) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CardAddedScreenEnglishPreview() {
    StudyChineseTheme { CardAddedScreen(state = AddedCardLanguage.English) }
}

/**
 * LOOKUP-10 / Chưa có từ này / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=292-6200
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun WordNotFoundScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LookupRoutes.WordNotFound, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun WordNotFoundScreenPreview() {
    StudyChineseTheme { WordNotFoundScreen() }
}
