package com.example.languagelearning.feature.profile.screens

import com.example.languagelearning.core.ui.v2.*

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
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
import com.example.languagelearning.core.preferences.AppTheme
import com.example.languagelearning.feature.profile.ProfileUiState

/**
 * PROFILE-06 / Giao diện của bạn / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=267-3253
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun AppearanceScreen(actions: ScreenActions = ScreenActions.Preview, state: ProfileUiState = ProfileUiState(),
    onTheme: (AppTheme) -> Unit = {}, onApply: () -> Unit = { actions.navigate("PROFILE-01") }) {
    V2Screen("PROFILE-06", actions, V2Bindings(
        selected = mapOf("Option / Theo hệ thống" to (state.theme == AppTheme.System),
            "Option / Sáng" to (state.theme == AppTheme.Light), "Option / Tối" to (state.theme == AppTheme.Dark)),
        handlers = mapOf("Option / Theo hệ thống" to { onTheme(AppTheme.System) },
            "Option / Sáng" to { onTheme(AppTheme.Light) }, "Option / Tối" to { onTheme(AppTheme.Dark) }, "CTA / Áp dụng" to onApply),
        busy = state.busy, error = state.error, message = state.message,
    ))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun AppearanceScreenPreview() {
    StudyChineseTheme { AppearanceScreen() }
}
