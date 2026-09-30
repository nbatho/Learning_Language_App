package com.example.languagelearning.feature.state.screens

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

enum class ConflictTarget { Card, Plan }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Card: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-18084
 * Plan: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-18095
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun ConflictScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: ConflictTarget = ConflictTarget.Card,
) {
    val isCard = state == ConflictTarget.Card
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(if (isCard) R.string.state_06_001 else R.string.state_07_001), onClick = { actions.navigate(if (isCard) "REVIEW-02" else "PLAN-05") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(if (isCard) R.string.state_06_002 else R.string.state_07_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isCard) R.string.state_06_003 else R.string.state_07_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isCard) R.string.state_06_004 else R.string.state_07_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(if (isCard) R.string.state_06_005 else R.string.state_07_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
            StudyText(stringResource(if (isCard) R.string.state_06_006 else R.string.state_07_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(if (isCard) R.string.state_06_007 else R.string.state_07_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
    }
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
