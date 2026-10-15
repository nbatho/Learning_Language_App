package com.example.languagelearning.feature.practice.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

/**
 * PRACTICE-15 / Luyện thêm, nói rõ hơn / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=293-6969
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun PronunciationResultScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen("PRACTICE-15", actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PronunciationResultScreenPreview() {
    StudyChineseTheme { PronunciationResultScreen() }
}
