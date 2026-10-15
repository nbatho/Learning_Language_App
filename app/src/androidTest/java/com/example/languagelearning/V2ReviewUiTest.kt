package com.example.languagelearning

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.languagelearning.app.navigation.StudyChineseApp
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import org.junit.Rule
import org.junit.Test

class V2ReviewUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun meaningsAndFourRatingsAppearOnlyAfterFlipping() {
        compose.setContent { StudyChineseTheme { StudyChineseApp(startRoute = "REVIEW-02") } }
        compose.onNodeWithText("xin chào").assertDoesNotExist()
        listOf("Học lại", "Khó", "Tốt", "Dễ").forEach { compose.onNodeWithText(it).assertDoesNotExist() }
        compose.onNodeWithText("Lật thẻ").performClick()
        compose.onNodeWithText("xin chào").performScrollTo().assertIsDisplayed()
        listOf("Học lại", "Khó", "Tốt", "Dễ").forEach { compose.onNodeWithText(it).assertIsDisplayed() }
        compose.onNodeWithText("Dễ").performClick()
        compose.onNodeWithText("Hoàn thành 12 thẻ!").assertExists()
    }
}
