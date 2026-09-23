package com.example.languagelearning.feature.community.screens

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
 * COMMUNITY-04 / Chia sẻ với nhóm / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17536
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun CreatePostScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.community_04_001), onClick = { actions.navigate("COMMUNITY-06") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(R.string.community_04_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.community_04_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.community_04_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyField(stringResource(R.string.community_04_005), stringResource(R.string.community_04_006), stringResource(R.string.community_04_007))
        StudyField(stringResource(R.string.community_04_008), stringResource(R.string.community_04_009), stringResource(R.string.community_04_010), multiline = true)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CreatePostScreenPreview() {
    StudyChineseTheme { CreatePostScreen() }
}
