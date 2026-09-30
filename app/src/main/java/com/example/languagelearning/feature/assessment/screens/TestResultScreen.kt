package com.example.languagelearning.feature.assessment.screens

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
 * Pending: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-16710
 * Complete: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-16758
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun TestResultScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: TestResultState = TestResultState.Pending,
) {
    val isPending = state == TestResultState.Pending
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(if (isPending) R.string.test_09_001 else R.string.test_13_001), onClick = { actions.navigate(if (isPending) "TEST-10" else "TEST-01") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(if (isPending) R.string.test_09_002 else R.string.test_13_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isPending) R.string.test_09_003 else R.string.test_13_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isPending) R.string.test_09_004 else R.string.test_13_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(if (isPending) R.string.test_09_005 else R.string.test_13_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isPending) R.string.test_09_006 else R.string.test_13_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(if (isPending) R.string.test_09_007 else R.string.test_13_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = if (isPending) StudyColor.Subtle else StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            when (state) {
                TestResultState.Pending -> {
                    StudyText(stringResource(R.string.test_09_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
                    StudyText(stringResource(R.string.test_09_009), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.test_09_010), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                TestResultState.Complete -> {
                    StudyText(stringResource(R.string.test_13_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.test_13_009), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.test_13_010), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
            }
        }
        when (state) {
            TestResultState.Pending -> {

            }
            TestResultState.Complete -> {
                StudyButton(stringResource(R.string.test_13_011), onClick = { actions.navigate("TEST-14") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
            }
        }
    }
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
