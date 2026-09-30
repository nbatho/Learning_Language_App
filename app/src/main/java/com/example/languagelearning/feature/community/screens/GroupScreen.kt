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

enum class GroupLanguage { Chinese, English }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Chinese: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17512
 * English: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-17624
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun GroupScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: GroupLanguage = GroupLanguage.Chinese,
) {
    val isChinese = state == GroupLanguage.Chinese
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (state) {
                GroupLanguage.Chinese -> {
                    StudyButton(stringResource(R.string.community_02_001), onClick = { actions.perform("COMMUNITY-02:CTA") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
                }
                GroupLanguage.English -> {
                    StudyButton(stringResource(R.string.community_11_001), onClick = { actions.navigate("COMMUNITY-01") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
                }
            }
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0, onClick = { actions.back() }) {
            StudyText(stringResource(if (isChinese) R.string.community_02_002 else R.string.community_11_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isChinese) R.string.community_02_003 else R.string.community_11_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isChinese) R.string.community_02_004 else R.string.community_11_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = if (isChinese) StudyColor.Transparent else StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = if (isChinese) 0 else 16, verticalPadding = 16) {
            StudyText(stringResource(if (isChinese) R.string.community_02_005 else R.string.community_11_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isChinese) R.string.community_02_006 else R.string.community_11_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(if (isChinese) R.string.community_02_007 else R.string.community_11_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = if (isChinese) StudyColor.Transparent else StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = if (isChinese) 0 else 16, verticalPadding = 16) {
            StudyText(stringResource(if (isChinese) R.string.community_02_008 else R.string.community_11_008), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
            StudyText(stringResource(if (isChinese) R.string.community_02_009 else R.string.community_11_009), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(if (isChinese) R.string.community_02_010 else R.string.community_11_010), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GroupScreenChinesePreview() {
    StudyChineseTheme { GroupScreen(state = GroupLanguage.Chinese) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GroupScreenEnglishPreview() {
    StudyChineseTheme { GroupScreen(state = GroupLanguage.English) }
}
