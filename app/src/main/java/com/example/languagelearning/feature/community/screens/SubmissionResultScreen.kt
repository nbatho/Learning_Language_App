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

enum class CommunitySubmission { Comment, Report }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Comment: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17600
 * Report: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17613
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun SubmissionResultScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: CommunitySubmission = CommunitySubmission.Comment,
) {
    val isComment = state == CommunitySubmission.Comment
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(if (isComment) R.string.community_09_001 else R.string.community_10_001), onClick = { actions.navigate(if (isComment) "COMMUNITY-05" else "COMMUNITY-03") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(if (isComment) R.string.community_09_002 else R.string.community_10_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isComment) R.string.community_09_003 else R.string.community_10_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isComment) R.string.community_09_004 else R.string.community_10_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(if (isComment) R.string.community_09_005 else R.string.community_10_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
            StudyText(stringResource(if (isComment) R.string.community_09_006 else R.string.community_10_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(if (isComment) R.string.community_09_007 else R.string.community_10_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        when (state) {
            CommunitySubmission.Comment -> {
                StudyButton(stringResource(R.string.community_09_008), onClick = { actions.navigate("COMMUNITY-05") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
                StudyButton(stringResource(R.string.community_09_009), onClick = { actions.perform("COMMUNITY-09:link:COMMUNITY-12") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
            }
            CommunitySubmission.Report -> {

            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SubmissionResultScreenCommentPreview() {
    StudyChineseTheme { SubmissionResultScreen(state = CommunitySubmission.Comment) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SubmissionResultScreenReportPreview() {
    StudyChineseTheme { SubmissionResultScreen(state = CommunitySubmission.Report) }
}
