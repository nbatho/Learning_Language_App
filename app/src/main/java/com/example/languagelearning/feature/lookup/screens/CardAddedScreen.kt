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

enum class AddedCardLanguage { Chinese, English }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Chinese: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-15674
 * English: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-15721
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun CardAddedScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: AddedCardLanguage = AddedCardLanguage.Chinese,
) {
    val isChinese = state == AddedCardLanguage.Chinese
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(if (isChinese) R.string.lookup_09_001 else R.string.lookup_13_001), onClick = { actions.navigate(if (isChinese) "REVIEW-02" else "REVIEW-06") }, background = StudyColor.Primary, foreground = StudyColor.OnPrimary)
        }
    }
    StudyScreen(gap = 16, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(if (isChinese) R.string.lookup_09_002 else R.string.lookup_13_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isChinese) R.string.lookup_09_003 else R.string.lookup_13_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isChinese) R.string.lookup_09_004 else R.string.lookup_13_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Subtle, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(if (isChinese) R.string.lookup_09_005 else R.string.lookup_13_005), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium)
            StudyText(stringResource(if (isChinese) R.string.lookup_09_006 else R.string.lookup_13_006), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(if (isChinese) R.string.lookup_09_007 else R.string.lookup_13_007), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        when (state) {
            AddedCardLanguage.Chinese -> {
                StudyButton(stringResource(R.string.lookup_09_008), onClick = { actions.navigate("LOOKUP-01") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
            }
            AddedCardLanguage.English -> {

            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CardAddedScreenChinesePreview() {
    StudyChineseTheme { CardAddedScreen(state = AddedCardLanguage.Chinese) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CardAddedScreenEnglishPreview() {
    StudyChineseTheme { CardAddedScreen(state = AddedCardLanguage.English) }
}
