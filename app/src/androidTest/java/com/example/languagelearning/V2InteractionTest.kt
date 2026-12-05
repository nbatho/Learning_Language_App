package com.example.languagelearning

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.navigation.ScreenArguments
import com.example.languagelearning.core.ui.navigation.Render
import com.example.languagelearning.domain.model.Paged
import com.example.languagelearning.domain.model.RadicalGuide
import com.example.languagelearning.domain.model.RadicalSummary
import com.example.languagelearning.domain.model.CommonRadical
import com.example.languagelearning.domain.model.DrawingPoint
import com.example.languagelearning.domain.model.HanziCharacter
import com.example.languagelearning.domain.model.HanziStroke
import com.example.languagelearning.domain.model.HanziStudyContent
import com.example.languagelearning.domain.repository.HandwritingRepository
import com.example.languagelearning.feature.chat.screens.ChatInterface
import com.example.languagelearning.feature.chat.navigation.ChatRoutes
import com.example.languagelearning.feature.hanzi.RadicalGuideViewModel
import com.example.languagelearning.feature.hanzi.navigation.HanziRoutes
import com.example.languagelearning.feature.hanzi.navigation.hanziDestinations
import com.example.languagelearning.feature.hanzi.HanziStudyRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.json.JSONObject

class V2InteractionTest {
    @get:Rule val compose = createComposeRule()

    @Test fun handwritingCanUndoAndClearNewStrokes() {
        val guides = hanziViewModel("好").apply { initialize("test-user") }
        compose.setContent { StudyChineseTheme { HanziStudyRoute(guides, HanziRoutes.Trace, ScreenActions.Preview, "好") } }
        val pad = compose.onNodeWithContentDescription("Vùng viết chữ Hán")
        val guide = compose.onNodeWithContentDescription("Nét mẫu chữ 好")
        compose.waitUntil(5_000) { guide.isDisplayed() }
        compose.onNodeWithText("Kiểm tra chữ").assertIsNotEnabled()
        compose.onNodeWithText("0 nét").assertExists()
        compose.onNodeWithText("3 / 6").assertDoesNotExist()
        val initialPad = pad.captureToImage().toPixelMap()
        val hasPremadeInk = (initialPad.width / 10 until initialPad.width * 9 / 10 step 8).any { x ->
            (initialPad.height / 10 until initialPad.height * 9 / 10 step 8).any { y ->
                val pixel = initialPad[x, y]
                pixel.green > 0.5f && pixel.red < 0.5f && pixel.blue < 0.2f
            }
        }
        assertFalse("The writing area must open with an empty learner layer", hasPremadeInk)
        compose.onNodeWithText("Ẩn nét mẫu").performClick()
        guide.assertDoesNotExist()
        val hiddenPad = pad.captureToImage().toPixelMap()
        val guideWasDrawn = (initialPad.width / 10 until initialPad.width * 9 / 10 step 8).any { x ->
            (initialPad.height / 10 until initialPad.height * 9 / 10 step 8).any { y ->
                initialPad[x, y] != hiddenPad[x, y]
            }
        }
        assertTrue("The reference outlines must visibly change the pad", guideWasDrawn)
        pad.performTouchInput { swipe(centerLeft, centerRight) }
        pad.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "1 nét mới"))
        compose.onNodeWithText("1 nét").assertExists()
        compose.onNodeWithText("Kiểm tra chữ").assertIsEnabled().performClick()
        compose.onNodeWithText("Tiếp tục viết").assertExists()
        guide.assertIsDisplayed()
        compose.onNodeWithText("Nét 1: chưa khớp với nét mẫu.").assertExists()
        compose.onNodeWithText("92%", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Hoàn tác").performClick()
        pad.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "0 nét mới"))
        pad.performTouchInput { swipe(topCenter, bottomCenter) }
        compose.onNodeWithText("Xóa").performClick()
        pad.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "0 nét mới"))
    }

    @Test fun tracingChecksOrderAndDirectionAgainstReferenceStrokes() {
        val guides = hanziViewModel("生").apply { initialize("test-user") }
        val assets = InstrumentationRegistry.getInstrumentation().context.assets
        val json = assets.open("hanzi/lesson-strokes.json").bufferedReader().use { JSONObject(it.readText()) }
        val medians = json.getJSONObject("characters").getJSONObject("生").getJSONArray("medians")
        val model = List(medians.length()) { index ->
            val points = medians.getJSONArray(index)
            List(points.length()) { pointIndex ->
                val point = points.getJSONArray(pointIndex)
                Offset(point.getDouble(0).toFloat() / 1024f, (900f - point.getDouble(1).toFloat()) / 1024f)
            }
        }
        compose.setContent { StudyChineseTheme { HanziStudyRoute(guides, HanziRoutes.Trace, ScreenActions.Preview, "生") } }
        val pad = compose.onNodeWithContentDescription("Vùng viết chữ Hán")
        compose.waitUntil(5_000) { pad.isDisplayed() }
        fun draw(points: List<Offset>) = pad.performTouchInput {
            fun pixel(point: Offset) = Offset(point.x * width, point.y * height)
            down(pixel(points.first()))
            for (point in points.drop(1)) moveTo(pixel(point))
            up()
        }

        draw(model[1])
        draw(model[0].asReversed())
        draw(model[2].asReversed())
        compose.onNode(hasText("Kiểm tra chữ") and hasClickAction()).performClick()
        compose.onNodeWithText("Còn thiếu 2 nét.").assertExists()
        compose.onNodeWithText("Nét 1: sai thứ tự, đây là nét mẫu số 2.").assertExists()
        compose.onNodeWithText("Nét 2: sai thứ tự và sai hướng, đây là nét mẫu số 1.").assertExists()
        compose.onNodeWithText("Nét 3: sai hướng.").assertExists()
        compose.onNodeWithText("Xóa").performClick()
        compose.onNodeWithText("Kết quả kiểm tra").assertDoesNotExist()

        model.forEach(::draw)
        compose.onNode(hasText("Kiểm tra chữ") and hasClickAction()).performClick()
        compose.onNodeWithText("Tất cả các nét đều đúng thứ tự và đúng hướng.").assertExists()
    }

    @Test fun hanziLibraryAndRadicalsUseDifferentLayoutsAndFilterByStrokes() {
        val guides = hanziViewModel()
        val screens = hanziDestinations(guides, true).associateBy { it.route }

        val route = androidx.compose.runtime.mutableStateOf(HanziRoutes.Library)
        var characterRoute: String? = null
        compose.setContent {
            StudyChineseTheme {
                screens.getValue(route.value).Render(ScreenActions(navigate = {
                    if (it == HanziRoutes.Radicals) route.value = it else characterRoute = it
                }), ScreenArguments())
            }
        }
        compose.runOnIdle { guides.initialize("test-user") }
        compose.onNodeWithText("Các nét cơ bản").assertExists()
        compose.onNodeWithText("你").performClick()
        compose.runOnIdle { assertEquals("${HanziRoutes.CharacterDetails}?character=%E4%BD%A0", characterRoute) }
        compose.onNodeWithText("Bộ thủ").performClick()
        compose.onNodeWithText("Bộ thủ thường gặp").assertExists()
        compose.onNodeWithText("女").assertExists()
        compose.onNode(hasText("4 nét") and SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected))
            .performClick().assertIsSelected()
        compose.onNodeWithText("女").assertDoesNotExist()
        compose.onNodeWithText("木").assertExists()
        compose.onNodeWithText("Tất cả").performClick()
        compose.onNodeWithText("Xem đủ 214 bộ thủ").performScrollTo().performClick()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Bộ 1 · 1 nét").fetchSemanticsNodes().isNotEmpty() }
    }

    @Test fun pinyinTheoryOpensQuizAndAnswersCountOnlyOnce() {
        val screens = hanziDestinations(hanziViewModel(), true).associateBy { it.route }
        val route = androidx.compose.runtime.mutableStateOf(HanziRoutes.PinyinTones)
        compose.setContent {
            StudyChineseTheme {
                screens.getValue(route.value).Render(ScreenActions(navigate = { route.value = it }))
            }
        }
        // The entry point sits in V2Screen's footer slot, which lives outside the scrolling
        // column, so scrolling to it only works when the layout puts it in the body instead.
        val quizEntry = compose.onNodeWithText("Luyện nghe & chọn dấu")
        runCatching { quizEntry.performScrollTo() }
        quizEntry.performClick()
        compose.onNodeWithContentDescription("Phát âm tiết mẫu").assertExists()
        compose.onNodeWithText("Câu tiếp theo").assertIsNotEnabled()
        compose.onNodeWithText("mà").performClick()
        compose.onNodeWithText("Chưa đúng, cùng nghe lại").assertExists()
        compose.onNodeWithText("mā").assertExists()
        compose.onNodeWithText("Câu tiếp theo").performClick()
        compose.onNodeWithText("Câu 2 / 10").assertExists()
        compose.onNodeWithText("má").performClick()
        compose.onNodeWithText("Chính xác").assertExists()
    }

    @Test fun aiComposerRetainsDraftWhenServiceIsUnavailable() {
        compose.setContent { StudyChineseTheme { ChatInterface(ChatRoutes.ConversationChinese, ScreenActions.Preview) } }
        compose.onNodeWithContentDescription("Tin nhắn").performTextInput("Xin chào")
        compose.onNodeWithContentDescription("Gửi tin nhắn").performClick()
        val unavailable = InstrumentationRegistry.getInstrumentation().targetContext.getString(R.string.chat_send_unavailable)
        compose.onNodeWithText(unavailable).assertExists()
        compose.onNodeWithContentDescription("Tin nhắn").assertTextContains("Xin chào")
    }
}

private fun hanziViewModel(character: String = "你") = RadicalGuideViewModel(object : HandwritingRepository {
    override suspend fun getStudyContent(languageCode: String) = hanziStudyFixture(character)
    override suspend fun listStrokeGuides(languageCode: String, limit: Int?, cursor: String?) =
        Paged(listOf(RadicalSummary("1", "zh", 1, "一", "一", 1, emptyList())), null)
    override suspend fun getStrokeGuide(character: String, languageCode: String?): RadicalGuide =
        error("This test only opens the list")
})

internal fun hanziStudyFixture(character: String = "你"): HanziStudyContent {
    val glyph = InstrumentationRegistry.getInstrumentation().context.assets.open("hanzi/lesson-strokes.json").bufferedReader().use {
        JSONObject(it.readText()).getJSONObject("characters").getJSONObject(character)
    }
    val outlines = glyph.getJSONArray("strokes")
    val medians = glyph.getJSONArray("medians")
    val strokes = List(outlines.length()) { index ->
        val median = medians.getJSONArray(index)
        HanziStroke(outlines.getString(index), List(median.length()) {
            val point = median.getJSONArray(it)
            DrawingPoint(point.getDouble(0), point.getDouble(1))
        })
    }
    val (pinyin, meaning) = when (character) {
        "好" -> "hǎo" to "tốt"
        "生" -> "shēng" to "sinh"
        else -> "nǐ" to "bạn"
    }
    return HanziStudyContent(
        character, listOf(CommonRadical("女", 3, "女"), CommonRadical("木", 4, "木")),
        listOf(HanziCharacter(character, pinyin, meaning, 3, listOf("亻"), strokes)),
    )
}
