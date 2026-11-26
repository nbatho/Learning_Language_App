package com.example.languagelearning

import android.graphics.Bitmap
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.feature.practice.writing.*
import com.example.languagelearning.feature.practice.writing.WritingPracticeScreen
import java.io.File
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class WritingPracticeUiTest {
    @get:Rule val compose = createComposeRule()
    private fun shot(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        File(context.getExternalFilesDir(null), "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
    @Test fun englishArrangeSupportsRemoveCheckAndNext() {
        compose.setContent { StudyChineseTheme { Surface { WritingPracticeScreen(persistDemo = false) } } }
        compose.onNodeWithText("Kiểm tra").assertIsNotEnabled()
        compose.onNodeWithTag("option-1").performScrollTo().performClick()
        compose.onNodeWithTag("selected-1").performScrollTo().performClick()
        compose.onNodeWithTag("selected-1").assertDoesNotExist()
        listOf(1, 3, 2, 0).forEach { compose.onNodeWithTag("option-$it").performScrollTo().performClick() }
        compose.onNodeWithText("Kiểm tra").performClick()
        compose.onNodeWithText("Chính xác!").performScrollTo().assertIsDisplayed()
        shot("writing-en-correct")
        compose.onNodeWithText("Tiếp tục").performClick()
        compose.onNodeWithContentDescription("Câu 2 / 3").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Bạn đã hoàn thành!").assertDoesNotExist()
    }
    @Test fun englishGapReviewKeepsFirstScore() {
        compose.setContent { StudyChineseTheme { Surface { WritingPracticeScreen(mode = WritingMode.GAP, persistDemo = false) } } }
        listOf(0, 1, 2).forEach { selected ->
            compose.onNodeWithTag("option-$selected").performScrollTo().performClick()
            compose.onNodeWithText("Kiểm tra").performClick()
            compose.onNodeWithText("Tiếp tục").performClick()
        }
        compose.onNodeWithText("2 / 3").performScrollTo().assertIsDisplayed()
        shot("writing-result")
        compose.onNodeWithText("Luyện lại câu sai").performClick()
        compose.onNodeWithTag("option-1").performScrollTo().performClick()
        compose.onNodeWithText("Kiểm tra").performClick()
        compose.onNodeWithText("Tiếp tục").performClick()
        compose.onNodeWithText("2 / 3").performScrollTo().assertIsDisplayed()
    }
    @Test fun chineseModesSupportPinyinAndFeedback() {
        var mode by mutableStateOf(WritingMode.ARRANGE)
        compose.setContent { StudyChineseTheme { Surface { key(mode) { WritingPracticeScreen(language = WritingLanguage.ZH, mode = mode, persistDemo = false) } } } }
        compose.onNodeWithText("xuésheng").assertExists()
        shot("writing-zh-arrange")
        compose.onNodeWithContentDescription("Hiện pinyin").performScrollTo().performClick()
        compose.onNodeWithText("xuésheng").assertDoesNotExist()
        listOf(1, 2, 0).forEach { compose.onNodeWithTag("option-$it").performScrollTo().performClick() }
        compose.onNodeWithText("Kiểm tra").performClick()
        compose.onNodeWithText("Chính xác!").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { mode = WritingMode.GAP }
        compose.onNodeWithTag("option-1").performScrollTo().performClick()
        compose.onNodeWithText("Kiểm tra").performClick()
        compose.onNodeWithText("Chưa đúng, cùng xem lại").performScrollTo().assertIsDisplayed()
        shot("writing-zh-wrong")
    }
    @Test fun draftRestoresSelectionAndSeparatesLanguageAndMode() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = context.getSharedPreferences("writing_ui_demo_v1", 0)
        prefs.edit().clear().commit()
        try {
            val store = WritingDemoStore(context, WritingLanguage.ZH, WritingMode.ARRANGE)
            val saved = WritingSession(index = 1, selected = listOf(2, 0), firstResults = listOf(true), pinyin = false)
            store.save(saved)
            assertEquals(saved, WritingDemoStore(context, WritingLanguage.ZH, WritingMode.ARRANGE).load())
            assertEquals(WritingSession(), WritingDemoStore(context, WritingLanguage.EN, WritingMode.ARRANGE).load())
            assertEquals(WritingSession(), WritingDemoStore(context, WritingLanguage.ZH, WritingMode.GAP).load())
            compose.setContent { StudyChineseTheme { Surface { WritingPracticeScreen(language = WritingLanguage.ZH) } } }
            compose.onNodeWithContentDescription("Quay lại").performClick()
            compose.onNodeWithText(context.getString(R.string.writing_leave_title)).assertIsDisplayed()
            compose.onNodeWithText(context.getString(R.string.writing_stay)).performClick()
            compose.onNodeWithText("Tiếp tục lượt đang làm").performClick()
            compose.onNodeWithTag("selected-2").assertExists()
            compose.onNodeWithTag("selected-0").assertExists()
            compose.onNodeWithContentDescription("Câu 2 / 3").assertExists()
        } finally { prefs.edit().clear().commit() }
    }
}
