package com.example.languagelearning.feature.chat.screens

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
import com.example.languagelearning.feature.chat.components.ChatComposer

enum class ConversationState { Chinese, English, Responding, SendError }

/**
 * Shared layout for related design states. Routes select the initial demo state.
 * Chinese: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-18251
 * English: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-18276
 * Responding: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-18299
 * SendError: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-18322
 * TO-DO: Supply real feature state when the data layer is connected.
 */
@Composable
fun ConversationScreen(
    actions: ScreenActions = ScreenActions.Preview,
    state: ConversationState = ConversationState.Chinese,
) {
    val composerHint = when (state) {
        ConversationState.Chinese -> R.string.chat_02_001
        ConversationState.English -> R.string.chat_03_001
        ConversationState.Responding -> R.string.chat_04_001
        ConversationState.SendError -> R.string.chat_05_001
    }
    val sendLabel = when (state) {
        ConversationState.Chinese -> R.string.chat_02_002
        ConversationState.English -> R.string.chat_03_002
        ConversationState.Responding -> R.string.chat_04_002
        ConversationState.SendError -> R.string.chat_05_002
    }
    val sendAction = when (state) {
        ConversationState.Chinese -> "CHAT-02:send"
        ConversationState.English -> "CHAT-03:send"
        ConversationState.Responding -> "CHAT-04:send"
        ConversationState.SendError -> "CHAT-05:send"
    }
    val eyebrow = when (state) {
        ConversationState.Chinese -> R.string.chat_02_003
        ConversationState.English -> R.string.chat_03_003
        ConversationState.Responding -> R.string.chat_04_003
        ConversationState.SendError -> R.string.chat_05_003
    }
    val title = when (state) {
        ConversationState.Chinese -> R.string.chat_02_004
        ConversationState.English -> R.string.chat_03_004
        ConversationState.Responding -> R.string.chat_04_004
        ConversationState.SendError -> R.string.chat_05_004
    }
    val description = when (state) {
        ConversationState.Chinese -> R.string.chat_02_005
        ConversationState.English -> R.string.chat_03_005
        ConversationState.Responding -> R.string.chat_04_005
        ConversationState.SendError -> R.string.chat_05_005
    }
    val assistantLabel = when (state) {
        ConversationState.Chinese -> R.string.chat_02_006
        ConversationState.English -> R.string.chat_03_006
        ConversationState.Responding -> R.string.chat_04_006
        ConversationState.SendError -> R.string.chat_05_006
    }
    val introduction = when (state) {
        ConversationState.Chinese -> R.string.chat_02_007
        ConversationState.English -> R.string.chat_03_007
        ConversationState.Responding -> R.string.chat_04_007
        ConversationState.SendError -> R.string.chat_05_007
    }
    val learnerLabel = when (state) {
        ConversationState.Chinese -> R.string.chat_02_008
        ConversationState.English -> R.string.chat_03_008
        ConversationState.Responding -> R.string.chat_04_008
        ConversationState.SendError -> R.string.chat_05_008
    }
    val responseBackground = when (state) {
        ConversationState.Chinese -> StudyColor.Surface
        ConversationState.English -> StudyColor.Surface
        ConversationState.Responding -> StudyColor.Subtle
        ConversationState.SendError -> StudyColor.Subtle
    }
    val followUpLabel = when (state) {
        ConversationState.Chinese -> R.string.chat_02_014
        ConversationState.English -> R.string.chat_03_012
        ConversationState.Responding -> R.string.chat_04_012
        ConversationState.SendError -> R.string.chat_05_012
    }
    val followUpAction = when (state) {
        ConversationState.Chinese -> "CHAT-02:Chat / Suggested follow-up"
        ConversationState.English -> "CHAT-03:Chat / Suggested follow-up"
        ConversationState.Responding -> "CHAT-04:Chat / Stop response"
        ConversationState.SendError -> "CHAT-05:Chat / Retry send"
    }
    val followUpBackground = when (state) {
        ConversationState.Chinese -> StudyColor.Surface
        ConversationState.English -> StudyColor.Surface
        ConversationState.Responding -> StudyColor.Surface
        ConversationState.SendError -> StudyColor.Primary
    }
    val followUpForeground = when (state) {
        ConversationState.Chinese -> StudyColor.Primary
        ConversationState.English -> StudyColor.Primary
        ConversationState.Responding -> StudyColor.Primary
        ConversationState.SendError -> StudyColor.OnPrimary
    }
    val footer: (@Composable () -> Unit)? = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChatComposer(stringResource(composerHint), stringResource(sendLabel), onSend = { actions.perform(sendAction) })
        }
    }
    StudyScreen(gap = 12, footer = footer) {
        StudyPanel(color = StudyColor.Background, radius = 0, gap = 6, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(eyebrow), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(title), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 35, weight = FontWeight.Bold)
            StudyText(stringResource(description), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(assistantLabel), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
            StudyText(stringResource(introduction), modifier = Modifier.fillMaxWidth())
        }
        StudyPanel(color = StudyColor.Primary, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            StudyText(stringResource(learnerLabel), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.OnPrimary)
            when (state) {
                ConversationState.Chinese -> {
                    StudyText(stringResource(R.string.chat_02_009), modifier = Modifier.fillMaxWidth(), size = 24, lineHeight = 36, weight = FontWeight.Medium, color = StudyColor.OnPrimary)
                }
                ConversationState.English -> {
                    StudyText(stringResource(R.string.chat_03_009), modifier = Modifier.fillMaxWidth(), color = StudyColor.OnPrimary)
                }
                ConversationState.Responding -> {
                    StudyText(stringResource(R.string.chat_04_009), modifier = Modifier.fillMaxWidth(), size = 24, lineHeight = 36, weight = FontWeight.Medium, color = StudyColor.OnPrimary)
                }
                ConversationState.SendError -> {
                    StudyText(stringResource(R.string.chat_05_009), modifier = Modifier.fillMaxWidth(), size = 24, lineHeight = 36, weight = FontWeight.Medium, color = StudyColor.OnPrimary)
                }
            }
        }
        StudyPanel(color = responseBackground, radius = 12, gap = 8, horizontalPadding = 16, verticalPadding = 16) {
            when (state) {
                ConversationState.Chinese -> {
                    StudyText(stringResource(R.string.chat_02_010), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
                    StudyText(stringResource(R.string.chat_02_011), modifier = Modifier.fillMaxWidth(), size = 24, lineHeight = 36, weight = FontWeight.Medium)
                    StudyText(stringResource(R.string.chat_02_012), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
                    StudyText(stringResource(R.string.chat_02_013), modifier = Modifier.fillMaxWidth())
                }
                ConversationState.English -> {
                    StudyText(stringResource(R.string.chat_03_010), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Muted)
                    StudyText(stringResource(R.string.chat_03_011), modifier = Modifier.fillMaxWidth())
                }
                ConversationState.Responding -> {
                    StudyText(stringResource(R.string.chat_04_010), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
                    StudyText(stringResource(R.string.chat_04_011), modifier = Modifier.fillMaxWidth())
                }
                ConversationState.SendError -> {
                    StudyText(stringResource(R.string.chat_05_010), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold, color = StudyColor.Error)
                    StudyText(stringResource(R.string.chat_05_011), modifier = Modifier.fillMaxWidth())
                }
            }
        }
        StudyButton(stringResource(followUpLabel), onClick = { actions.perform(followUpAction) }, background = followUpBackground, foreground = followUpForeground)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConversationScreenChinesePreview() {
    StudyChineseTheme { ConversationScreen(state = ConversationState.Chinese) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConversationScreenEnglishPreview() {
    StudyChineseTheme { ConversationScreen(state = ConversationState.English) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConversationScreenRespondingPreview() {
    StudyChineseTheme { ConversationScreen(state = ConversationState.Responding) }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ConversationScreenSendErrorPreview() {
    StudyChineseTheme { ConversationScreen(state = ConversationState.SendError) }
}
