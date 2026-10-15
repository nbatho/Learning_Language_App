package com.example.languagelearning.feature.assessment.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

enum class TestResultState { Pending, Complete }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Pending: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8121
 * Complete: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=296-8347
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun TestResultScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: TestResultState = TestResultState.Pending,
) {
    V2Screen(if (state == TestResultState.Pending) "TEST-09" else "TEST-13", actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestResultScreenPendingPreview() {
    StudyChineseTheme { TestResultScreen(state = TestResultState.Pending) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun TestResultScreenCompletePreview() {
    StudyChineseTheme { TestResultScreen(state = TestResultState.Complete) }
}
