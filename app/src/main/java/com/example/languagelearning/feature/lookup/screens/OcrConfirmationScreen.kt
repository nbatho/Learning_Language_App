package com.example.languagelearning.feature.lookup.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

/**
 * LOOKUP-06 / Kiểm tra chữ nhận dạng / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=292-6002
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun OcrConfirmationScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen("LOOKUP-06", actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun OcrConfirmationScreenPreview() {
    StudyChineseTheme { OcrConfirmationScreen() }
}
