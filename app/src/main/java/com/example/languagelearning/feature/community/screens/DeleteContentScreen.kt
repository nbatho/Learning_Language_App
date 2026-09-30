package com.example.languagelearning.feature.community.screens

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

enum class DeleteContentTarget { Post, Comment }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Post: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17575
 * Comment: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17636
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun DeleteContentScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: DeleteContentTarget = DeleteContentTarget.Post,
) {
    val isPost = state == DeleteContentTarget.Post
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(if (isPost) R.string.community_07_001 else R.string.community_12_001), onClick = { actions.perform(if (isPost) "COMMUNITY-07:CTA" else "COMMUNITY-12:CTA") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(if (isPost) R.string.community_07_002 else R.string.community_12_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isPost) R.string.community_07_003 else R.string.community_12_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isPost) R.string.community_07_004 else R.string.community_12_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 24, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(if (isPost) R.string.community_07_005 else R.string.community_12_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isPost) R.string.community_07_006 else R.string.community_12_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(if (isPost) R.string.community_07_007 else R.string.community_12_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyButton(stringResource(if (isPost) R.string.community_07_008 else R.string.community_12_008), onClick = { actions.navigate(if (isPost) "COMMUNITY-06" else "COMMUNITY-09") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun DeleteContentScreenPostPreview() {
    StudyChineseTheme { DeleteContentScreen(state = DeleteContentTarget.Post) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun DeleteContentScreenCommentPreview() {
    StudyChineseTheme { DeleteContentScreen(state = DeleteContentTarget.Comment) }
}
