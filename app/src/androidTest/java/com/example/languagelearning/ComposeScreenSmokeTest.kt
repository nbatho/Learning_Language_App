package com.example.languagelearning

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.languagelearning.app.navigation.StudyChineseApp
import com.example.languagelearning.app.navigation.studyScreens
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.feature.chat.navigation.chatScreens
import com.example.languagelearning.feature.community.navigation.communityScreens
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ComposeScreenSmokeTest {
    @get:Rule val compose = createComposeRule()

    @Test fun everyScreenRendersAtCompactWidthAndLargeText() {
        val screens = studyScreens + chatScreens + communityScreens
        assertEquals(screens.size, screens.map { it.route }.distinct().size)
        var index by mutableIntStateOf(0)
        var largeText by mutableStateOf(false)
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, if (largeText) 1.3f else 1f)) {
                StudyChineseTheme(darkTheme = largeText) {
                    Surface {
                        Box(Modifier.size(320.dp, 568.dp)) {
                            key(index, largeText) { screens[index].content(ScreenActions.Preview) }
                        }
                    }
                }
            }
        }
        for (scaled in listOf(false, true)) {
            screens.indices.forEach { next ->
                compose.runOnIdle { index = next; largeText = scaled }
                compose.waitForIdle()
                compose.onRoot().assertExists()
            }
        }
    }

    @Test fun mainTabsNavigateToTheirFeatureScreens() {
        compose.setContent { StudyChineseTheme { StudyChineseApp() } }
        compose.onNodeWithText("Học một chút, giỏi hơn!").assertIsDisplayed()
        compose.onNodeWithText("Học tập").performClick()
        compose.onNodeWithText("Không gian học tập").assertIsDisplayed()
        compose.onNodeWithText("Ôn tập").performClick()
        compose.onNodeWithText("Ôn đúng lúc, nhớ lâu").assertIsDisplayed()
        compose.onNodeWithText("Tra cứu").performClick()
        compose.onNodeWithText("Tra cứu từ").assertIsDisplayed()
        compose.onAllNodesWithText("Cá nhân").onLast().performClick()
        compose.onNodeWithText("Hồ sơ của bạn").assertIsDisplayed()
    }

    @Test fun loginIsAnUnimplementedOperation() {
        compose.setContent { StudyChineseTheme { StudyChineseApp(startRoute = "AUTH-05") } }
        compose.onNodeWithText("Đăng nhập").performClick()
        compose.onNodeWithText("Chào mừng trở lại").assertIsDisplayed()
        compose.onNodeWithText("Học một chút, giỏi hơn!").assertDoesNotExist()
    }

    @Test fun ieltsSelectionIsPreservedAcrossTabsAndCourseSwitch() {
        compose.setContent { StudyChineseTheme { StudyChineseApp(startRoute = "HOME-02") } }
        compose.onNodeWithText("Tiến gần mục tiêu IELTS").assertIsDisplayed()
        compose.onNodeWithText("Học tập").performClick()
        compose.onNodeWithText("Luyện Writing & Speaking", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Ôn tập").performClick()
        compose.onNodeWithText("Từ vựng học thuật").assertIsDisplayed()
        compose.onNodeWithText("Tra cứu").performClick()
        compose.onNodeWithText("IELTS Academic · Tra cứu").assertIsDisplayed()
        compose.onNodeWithText("Học tập").performClick()
        compose.onNodeWithText("Khóa học của bạn", substring = true).performScrollTo().performClick()
        compose.onNodeWithText("HSK 3.0 · Cấp 1").performClick()
        compose.onNodeWithText("Học một chút, giỏi hơn!").assertIsDisplayed()
        compose.onNodeWithText("Ôn tập").performClick()
        compose.onNodeWithText("12 từ đến hạn").assertIsDisplayed()
    }

    @Test fun deferredFeaturesAreHiddenAndProfilePlanIsReachable() {
        compose.setContent { StudyChineseTheme { StudyChineseApp() } }
        compose.onNodeWithText("Luyện hội thoại với trợ lý", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Cá nhân").performClick()
        compose.onNodeWithText("Cộng đồng", substring = true).assertDoesNotExist()
        compose.onNodeWithText("Kế hoạch học", substring = true).performScrollTo().performClick()
        compose.onNodeWithText("Kế hoạch của bạn").assertIsDisplayed()
    }
}
