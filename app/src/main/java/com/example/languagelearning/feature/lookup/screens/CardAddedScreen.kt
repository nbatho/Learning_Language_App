package com.example.languagelearning.feature.lookup.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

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
    V2Screen(if (state == AddedCardLanguage.Chinese) "LOOKUP-09" else "LOOKUP-13", actions)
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
