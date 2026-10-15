package com.example.languagelearning.feature.state.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

enum class ConflictTarget { Card, Plan }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Card: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5845
 * Plan: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=290-5876
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun ConflictScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: ConflictTarget = ConflictTarget.Card,
) {
    V2Screen(if (state == ConflictTarget.Card) "STATE-06" else "STATE-07", actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConflictScreenCardPreview() {
    StudyChineseTheme { ConflictScreen(state = ConflictTarget.Card) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConflictScreenPlanPreview() {
    StudyChineseTheme { ConflictScreen(state = ConflictTarget.Plan) }
}
