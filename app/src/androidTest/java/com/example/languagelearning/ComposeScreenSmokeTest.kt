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
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ComposeScreenSmokeTest {
    @get:Rule val compose = createComposeRule()

    @Test fun everyScreenRendersAtCompactWidthAndLargeText() {
        assertEquals(studyScreens.size, studyScreens.map { it.route }.distinct().size)
        var index by mutableIntStateOf(0)
        var largeText by mutableStateOf(false)
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, if (largeText) 1.3f else 1f)) {
                StudyChineseTheme(darkTheme = largeText) {
                    Surface {
                        Box(Modifier.size(320.dp, 568.dp)) {
                            key(index, largeText) { studyScreens[index].content(ScreenActions.Preview) }
                        }
                    }
                }
            }
        }
        for (scaled in listOf(false, true)) {
            studyScreens.indices.forEach { next ->
                compose.runOnIdle { index = next; largeText = scaled }
                compose.waitForIdle()
                compose.onRoot().assertExists()
            }
        }
    }

    @Test fun mainTabsNavigateToTheirFeatureScreens() {
        compose.setContent { StudyChineseTheme { StudyChineseApp() } }
        compose.onNodeWithText("Chào buổi sáng, An").assertIsDisplayed()
        compose.onNodeWithText("Khóa học").performClick()
        compose.onNodeWithText("Khóa học của bạn").assertIsDisplayed()
        compose.onNodeWithText("Ôn tập").performClick()
        compose.onNodeWithText("Đến lúc ôn lại").assertIsDisplayed()
        compose.onNodeWithText("Tra cứu").performClick()
        compose.onNodeWithText("Tra cứu từ").assertIsDisplayed()
        compose.onAllNodesWithText("Cá nhân").onLast().performClick()
        compose.onNodeWithText("Góc học tập của An").assertIsDisplayed()
    }

    @Test fun loginIsAnUnimplementedOperation() {
        compose.setContent { StudyChineseTheme { StudyChineseApp(startRoute = "AUTH-05") } }
        compose.onNodeWithText("Đăng nhập").performClick()
        compose.onNodeWithText("Chào mừng trở lại").assertIsDisplayed()
        compose.onNodeWithText("Chào buổi sáng, An").assertDoesNotExist()
    }
}
