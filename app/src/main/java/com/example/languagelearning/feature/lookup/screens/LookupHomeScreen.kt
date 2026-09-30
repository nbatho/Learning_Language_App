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

enum class LookupLanguage { Chinese, English }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Chinese: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-15568
 * English: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-15697
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun LookupHomeScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: LookupLanguage = LookupLanguage.Chinese,
) {
    val isChinese = state == LookupLanguage.Chinese
    StudyScreen(gap = 16) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(if (isChinese) R.string.lookup_01_002 else R.string.lookup_11_002), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(if (isChinese) R.string.lookup_01_003 else R.string.lookup_11_003), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(if (isChinese) R.string.lookup_01_004 else R.string.lookup_11_004), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyField(stringResource(if (isChinese) R.string.lookup_01_005 else R.string.lookup_11_005), stringResource(if (isChinese) R.string.lookup_01_006 else R.string.lookup_11_006), stringResource(if (isChinese) R.string.lookup_01_007 else R.string.lookup_11_007))
        StudyButton(stringResource(if (isChinese) R.string.lookup_01_001 else R.string.lookup_11_001), onClick = { actions.navigate(if (isChinese) "LOOKUP-02" else "LOOKUP-12") })
        when (state) {
            LookupLanguage.Chinese -> {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StudyButton(stringResource(R.string.redesign_scan_camera), modifier = Modifier.weight(1f),
                        onClick = { actions.navigate("LOOKUP-04") }, background = StudyColor.Surface, foreground = StudyColor.Heading)
                    StudyButton(stringResource(R.string.redesign_pick_image), modifier = Modifier.weight(1f),
                        onClick = { actions.navigate("LOOKUP-05") }, background = StudyColor.Surface, foreground = StudyColor.Heading)
                }
                StudyPanel(color = StudyColor.Transparent, radius = 0, gap = 8, horizontalPadding = 0, verticalPadding = 0) {
                    StudyText(stringResource(R.string.lookup_01_010), modifier = Modifier.fillMaxWidth(), size = 14, lineHeight = 20, weight = FontWeight.SemiBold)
                    StudyButton(stringResource(R.string.lookup_01_011), onClick = { actions.navigate("LOOKUP-02") }, background = StudyColor.Surface, foreground = StudyColor.Primary, align = TextAlign.Start)
                    StudyButton(stringResource(R.string.lookup_01_012), onClick = { actions.navigate("LOOKUP-HISTORY-RESULTS") }, background = StudyColor.Surface, foreground = StudyColor.Primary, align = TextAlign.Start)
                    StudyText(stringResource(R.string.lookup_01_013), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
                    StudyButton(stringResource(R.string.lookup_01_014), onClick = { actions.navigate("LOOKUP-08") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
                }
            }
            LookupLanguage.English -> {
                StudyButton(stringResource(R.string.lookup_11_008), onClick = { actions.navigate("LOOKUP-05") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LookupHomeScreenChinesePreview() {
    StudyChineseTheme { LookupHomeScreen(state = LookupLanguage.Chinese) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun LookupHomeScreenEnglishPreview() {
    StudyChineseTheme { LookupHomeScreen(state = LookupLanguage.English) }
}
