package com.example.languagelearning

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.chat.screens.ConversationScreen
import com.example.languagelearning.feature.hanzi.screens.HanziScreen
import org.junit.Rule
import org.junit.Test

class V2InteractionTest {
    @get:Rule val compose = createComposeRule()

    @Test fun handwritingCanUndoAndClearNewStrokes() {
        compose.setContent { StudyChineseTheme { HanziScreen("HANZI-04") } }
        val pad = compose.onNodeWithContentDescription("Vùng viết chữ Hán")
        compose.onNodeWithText("Tự so với mẫu").assertIsNotEnabled()
        compose.onNodeWithText("0 nét").assertExists()
        compose.onNodeWithText("3 / 6").assertDoesNotExist()
        pad.performTouchInput { swipe(centerLeft, centerRight) }
        pad.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "1 nét mới"))
        compose.onNodeWithText("1 nét").assertExists()
        compose.onNodeWithText("Tự so với mẫu").assertIsEnabled().performClick()
        compose.onNodeWithText("92%", substring = true).assertDoesNotExist()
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
