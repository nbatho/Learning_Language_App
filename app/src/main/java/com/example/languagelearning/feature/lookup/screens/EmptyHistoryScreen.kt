package com.example.languagelearning.feature.lookup.screens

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
 * Lookup history / empty / Light
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=67-2342
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun EmptyHistoryScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.lookup_history_empty_001), onClick = { actions.navigate("LOOKUP-02") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 16, gap = 12, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.lookup_history_empty_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.lookup_history_empty_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 36, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.lookup_history_empty_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyField(stringResource(R.string.lookup_history_empty_005), stringResource(R.string.lookup_history_empty_006), stringResource(R.string.lookup_history_empty_007))
        StudyButton(stringResource(R.string.lookup_history_empty_008), onClick = { actions.navigate("LOOKUP-04") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.lookup_history_empty_009), onClick = { actions.navigate("LOOKUP-05") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyText(stringResource(R.string.lookup_history_empty_010), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EmptyHistoryScreenPreview() {
    StudyChineseTheme { EmptyHistoryScreen() }
}
