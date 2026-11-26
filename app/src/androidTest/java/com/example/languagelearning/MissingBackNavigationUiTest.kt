package com.example.languagelearning

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.core.ui.v2.generated.v2Layouts
import com.example.languagelearning.core.ui.v2.needsBackButton
import com.example.languagelearning.feature.auth.screens.NewPasswordScreen
import com.example.languagelearning.feature.course.CourseUiState
import com.example.languagelearning.feature.course.screens.CourseCatalogScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MissingBackNavigationUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun missingBackButtonsAreVisibleAndReturnToCaller() {
        val routes = v2Layouts.filter { (route, factory) -> factory().needsBackButton(route) }.keys.toList()
        var route by mutableStateOf(routes.first())
        var backCount = 0
        val actions = ScreenActions(back = { backCount++ })
        compose.setContent {
            StudyChineseTheme { key(route) { V2Screen(route, actions) } }
        }
        routes.forEachIndexed { index, next ->
            compose.runOnIdle { route = next }
            compose.onNodeWithContentDescription("Quay lại").assertIsDisplayed().performClick()
            compose.runOnIdle { assertEquals(next, index + 1, backCount) }
        }
    }

    @Test fun newPasswordHasBackAlongsideLoginEscape() {
        var backCount = 0
        compose.setContent {
            StudyChineseTheme { NewPasswordScreen(ScreenActions(back = { backCount++ })) }
        }
        compose.onNodeWithContentDescription("Quay lại").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, backCount) }
        compose.onNodeWithText("‹  Đăng nhập").assertIsDisplayed()
    }

    @Test fun liveCourseSwitcherHasBackEvenWhenListingEnrollments() {
        var backCount = 0
        compose.setContent {
            StudyChineseTheme {
                CourseCatalogScreen(CourseUiState(), ScreenActions(back = { backCount++ }),
                    enrolledOnly = true, onCourse = {}, onRetry = {}, showBack = true)
            }
        }
        compose.onNodeWithContentDescription("Quay lại").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(1, backCount) }
    }
}
