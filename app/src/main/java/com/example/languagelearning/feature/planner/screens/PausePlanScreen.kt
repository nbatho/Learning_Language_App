package com.example.languagelearning.feature.planner.screens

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

enum class PausePlanState { Confirmation, Paused }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Confirmation: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8690
 * Paused: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8720
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun PausePlanScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: PausePlanState = PausePlanState.Confirmation,
) {
    V2Screen(if (state == PausePlanState.Confirmation) "PLAN-08" else "PLAN-09", actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PausePlanScreenConfirmationPreview() {
    StudyChineseTheme { PausePlanScreen(state = PausePlanState.Confirmation) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PausePlanScreenPausedPreview() {
    StudyChineseTheme { PausePlanScreen(state = PausePlanState.Paused) }
}
