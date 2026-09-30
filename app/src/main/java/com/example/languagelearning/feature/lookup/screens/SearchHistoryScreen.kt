package com.example.languagelearning.feature.lookup.screens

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

enum class SearchHistoryState { Available, Empty }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Available: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-15661
 * Empty: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-15732
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun SearchHistoryScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: SearchHistoryState = SearchHistoryState.Available,
) {
    val isAvailable = state == SearchHistoryState.Available
    val footer: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.lookup_history_empty_001), onClick = { actions.navigate("LOOKUP-02") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }
    StudyScreen(gap = 16, footer = if (isAvailable) null else footer) {
        when (state) {
            SearchHistoryState.Available -> {
                StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
                    StudyText(stringResource(R.string.lookup_08_001), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.lookup_08_002), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
                    StudyText(stringResource(R.string.lookup_08_003), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16, onClick = { actions.navigate("LOOKUP-03") }) {
                    StudyText(stringResource(R.string.lookup_08_004), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.lookup_08_005), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.lookup_08_006), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
                    StudyText(stringResource(R.string.lookup_08_007), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.lookup_08_008), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.lookup_08_009), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                StudyButton(stringResource(R.string.lookup_08_010), onClick = { actions.navigate("PROFILE-05") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
            }
            SearchHistoryState.Empty -> {
                StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
                    StudyText(stringResource(R.string.lookup_history_empty_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
                    StudyText(stringResource(R.string.lookup_history_empty_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
                    StudyText(stringResource(R.string.lookup_history_empty_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                }
                StudyField(stringResource(R.string.lookup_history_empty_005), stringResource(R.string.lookup_history_empty_006), stringResource(R.string.lookup_history_empty_007))
                StudyButton(stringResource(R.string.lookup_history_empty_008), onClick = { actions.navigate("LOOKUP-04") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
                StudyButton(stringResource(R.string.lookup_history_empty_009), onClick = { actions.navigate("LOOKUP-05") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
                StudyText(stringResource(R.string.lookup_history_empty_010), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SearchHistoryScreenAvailablePreview() {
    StudyChineseTheme { SearchHistoryScreen(state = SearchHistoryState.Available) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SearchHistoryScreenEmptyPreview() {
    StudyChineseTheme { SearchHistoryScreen(state = SearchHistoryState.Empty) }
}
