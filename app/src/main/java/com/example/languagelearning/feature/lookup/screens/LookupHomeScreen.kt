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
 * LOOKUP-01 / Một từ mới, một khám phá. / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=11-1314
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun LookupHomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.lookup_01_001), onClick = { actions.navigate("LOOKUP-02") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 16, gap = 12, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.lookup_01_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.lookup_01_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 36, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.lookup_01_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyField(stringResource(R.string.lookup_01_005), stringResource(R.string.lookup_01_006), stringResource(R.string.lookup_01_007))
        StudyButton(stringResource(R.string.lookup_01_008), onClick = { actions.navigate("LOOKUP-04") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.lookup_01_009), onClick = { actions.navigate("LOOKUP-05") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyPanel(color = StudyColor.Transparent, radius = 0, gap = 8, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.lookup_01_010), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold)
            StudyButton(stringResource(R.string.lookup_01_011), onClick = { actions.navigate("LOOKUP-02") }, background = StudyColor.Surface, foreground = StudyColor.Primary, align = TextAlign.Start)
            StudyButton(stringResource(R.string.lookup_01_012), onClick = { actions.navigate("LOOKUP-HISTORY-RESULTS") }, background = StudyColor.Surface, foreground = StudyColor.Primary, align = TextAlign.Start)
            StudyText(stringResource(R.string.lookup_01_013), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
            StudyButton(stringResource(R.string.lookup_01_014), onClick = { actions.navigate("LOOKUP-08") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LookupHomeScreenPreview() {
    StudyChineseTheme { LookupHomeScreen() }
}
