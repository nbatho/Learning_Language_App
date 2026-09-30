package com.example.languagelearning

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.languagelearning.app.navigation.studyScreens
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.feature.chat.navigation.chatScreens
import com.example.languagelearning.feature.community.navigation.communityScreens
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Shared layouts must retain the distinct actions of the original routes. */
class MergedScreenNavigationTest {
    @get:Rule val compose = createComposeRule()

    private data class Scenario(
        val route: String,
        val button: String,
        val expectedEvent: String,
        val scroll: Boolean = false,
    )

    @Test fun originalRoutesKeepTheirStateAndAction() {
        val scenarios = listOf(
            Scenario("AUTH-04", "Xác minh", "perform:AUTH-04:CTA"),
            Scenario("AUTH-07", "Xác minh lại", "perform:AUTH-07:CTA"),
            Scenario("COMMUNITY-07", "Xóa bài của tôi", "perform:COMMUNITY-07:CTA"),
            Scenario("COMMUNITY-12", "Xóa bình luận của tôi", "perform:COMMUNITY-12:CTA"),
            Scenario("LOOKUP-09", "Ôn thẻ vừa thêm", "navigate:REVIEW-02"),
            Scenario("LOOKUP-13", "Ôn thẻ vừa thêm", "navigate:REVIEW-06"),
            Scenario("CHAT-04", "Dừng trả lời", "perform:CHAT-04:Chat / Stop response", true),
            Scenario("CHAT-05", "Thử gửi lại", "perform:CHAT-05:Chat / Retry send", true),
        )
        var route by mutableStateOf(scenarios.first().route)
        val screens = studyScreens + chatScreens + communityScreens
        var event: String? = null
        val actions = ScreenActions(
            navigate = { event = "navigate:$it" },
            perform = { event = "perform:$it" },
        )
        compose.setContent {
            StudyChineseTheme {
                key(route) { screens.single { it.route == route }.content(actions) }
            }
        }
        scenarios.forEach { scenario ->
            compose.runOnIdle { route = scenario.route; event = null }
            compose.waitForIdle()
            val button = compose.onNodeWithText(scenario.button)
            if (scenario.scroll) button.performScrollTo()
            button.assertIsDisplayed().performClick()
            compose.runOnIdle { assertEquals(scenario.route, scenario.expectedEvent, event) }
        }
    }
}
