package com.example.languagelearning.feature.state.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

enum class FailedRequest { Load, Send }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Load: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5698
 * Send: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5816
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun RequestErrorScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: FailedRequest = FailedRequest.Load,
) {
    V2Screen(if (state == FailedRequest.Load) "STATE-03" else "STATE-05", actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RequestErrorScreenLoadPreview() {
    StudyChineseTheme { RequestErrorScreen(state = FailedRequest.Load) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun RequestErrorScreenSendPreview() {
    StudyChineseTheme { RequestErrorScreen(state = FailedRequest.Send) }
}
