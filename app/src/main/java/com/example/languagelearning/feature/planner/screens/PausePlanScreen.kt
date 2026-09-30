package com.example.languagelearning.feature.planner.screens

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
 * Confirmation: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17142
 * Paused: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17154
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun PausePlanScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: PausePlanState = PausePlanState.Confirmation,
) {
    val isConfirmation = state == PausePlanState.Confirmation
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(if (isConfirmation) R.string.plan_08_001 else R.string.plan_09_001), onClick = { actions.navigate(if (isConfirmation) "PLAN-09" else "PLAN-04") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        when (state) {
            PausePlanState.Confirmation -> {
                StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
                    StudyText(stringResource(R.string.plan_08_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.plan_08_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
                    StudyText(stringResource(R.string.plan_08_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                StudyPanel(color = StudyColor.Surface, radius = 24, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
                    StudyText(stringResource(R.string.plan_08_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.plan_08_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.plan_08_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                StudyButton(stringResource(R.string.plan_08_008), onClick = { actions.navigate("PLAN-05") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
            }
            PausePlanState.Paused -> {
                StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
                    StudyText(stringResource(R.string.plan_09_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.plan_09_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
                    StudyText(stringResource(R.string.plan_09_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
                    StudyText(stringResource(R.string.plan_09_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
                    StudyText(stringResource(R.string.plan_09_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.plan_09_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
            }
        }
    }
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
