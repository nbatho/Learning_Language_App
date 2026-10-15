package com.example.languagelearning

import androidx.compose.runtime.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.chat.screens.ConversationScreen
import com.example.languagelearning.feature.hanzi.screens.HanziScreen
import com.example.languagelearning.feature.profile.ProfileUiState
import com.example.languagelearning.feature.profile.screens.NotificationsScreen
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class V2InteractionTest {
    @get:Rule val compose = createComposeRule()

    @Test fun quietHoursAndDailyReminderKeepExistingSettingsCallbacks() {
        var state by mutableStateOf(ProfileUiState())
        var saves = 0
        compose.setContent { StudyChineseTheme { NotificationsScreen(state = state, permission = true,
            onReminder = { state = state.copy(reminder = it) }, onSave = { saves++ }) } }
        compose.onNodeWithContentDescription("Giờ yên lặng").performTextReplacement("23:00 – 08:00")
        compose.onNodeWithText("Lúc 19:00 hằng ngày").performClick()
        compose.onNodeWithText("Lưu cài đặt").performClick()
        compose.runOnIdle {
            assertEquals("23:00", state.reminder.quietStart)
            assertEquals("08:00", state.reminder.quietEnd)
            assertTrue(state.reminder.enabled)
            assertEquals(1, saves)
        }
    }

    @Test fun handwritingCanUndoAndClearNewStrokes() {
        compose.setContent { StudyChineseTheme { HanziScreen("HANZI-04") } }
        val pad = compose.onNodeWithContentDescription("Vùng viết chữ Hán")
        pad.performTouchInput { swipe(centerLeft, centerRight) }
        pad.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "1 nét mới"))
        compose.onNodeWithText("Hoàn tác").performClick()
        pad.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "0 nét mới"))
        pad.performTouchInput { swipe(topCenter, bottomCenter) }
        compose.onNodeWithText("Xóa").performClick()
        pad.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "0 nét mới"))
    }

    @Test fun aiComposerRetainsDraftWhenServiceIsUnavailable() {
        compose.setContent { StudyChineseTheme { ConversationScreen() } }
        compose.onNodeWithContentDescription("Tin nhắn").performTextInput("Xin chào")
        compose.onNodeWithContentDescription("Gửi tin nhắn").performClick()
        compose.onNodeWithText("Chưa kết nối dịch vụ AI.", substring = true).assertExists()
        compose.onNodeWithContentDescription("Tin nhắn").assertTextContains("Xin chào")
    }

    @Test fun availabilityDaysAllowMoreThanOneSelection() {
        compose.setContent { StudyChineseTheme { V2Screen("PLAN-03") } }
        compose.onNodeWithText("T3").performClick().assertIsSelected()
        compose.onNodeWithText("T2").assertIsSelected()
        compose.onNodeWithText("T4").assertIsSelected()
        compose.onNodeWithText("T3").performClick().assertIsNotSelected()
    }
}
