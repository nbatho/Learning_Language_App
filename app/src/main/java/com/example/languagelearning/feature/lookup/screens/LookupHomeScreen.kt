package com.example.languagelearning.feature.lookup.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes

enum class LookupLanguage { Chinese, English }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Chinese: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=267-3147
 * English: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=292-6228
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun LookupHomeScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: LookupLanguage = LookupLanguage.Chinese,
) {
    V2Screen(if (state == LookupLanguage.Chinese) LookupRoutes.LookupHomeChinese else LookupRoutes.LookupHomeEnglish, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LookupHomeScreenChinesePreview() {
    StudyChineseTheme { LookupHomeScreen(state = LookupLanguage.Chinese) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LookupHomeScreenEnglishPreview() {
    StudyChineseTheme { LookupHomeScreen(state = LookupLanguage.English) }
}
