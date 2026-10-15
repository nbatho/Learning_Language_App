package com.example.languagelearning.feature.practice.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

/**
 * PRACTICE-04 / Nói lời chào đầu tiên / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6560
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun PronunciationScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen("PRACTICE-04", actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PronunciationScreenPreview() {
    StudyChineseTheme { PronunciationScreen() }
}
