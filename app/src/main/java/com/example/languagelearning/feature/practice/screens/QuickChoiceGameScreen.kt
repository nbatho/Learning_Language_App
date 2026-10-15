package com.example.languagelearning.feature.practice.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

/**
 * PRACTICE-12 / Chọn thật nhanh / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=272-3650
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun QuickChoiceGameScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen("PRACTICE-12", actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun QuickChoiceGameScreenPreview() {
    StudyChineseTheme { QuickChoiceGameScreen() }
}
