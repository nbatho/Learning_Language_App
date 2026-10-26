package com.example.languagelearning

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import com.example.languagelearning.core.ui.navigation.Render
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.feature.review.navigation.reviewDestinations
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class FeatureNavigationUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun flippingEitherLanguageChangesStateWithoutNavigating() {
        var route by mutableStateOf("REVIEW-02")
        var navigation: String? = null
        var back = false
        val restoration = StateRestorationTester(compose)
        val actions = ScreenActions(navigate = { navigation = it }, back = { back = true })
        restoration.setContent {
            StudyChineseTheme {
                key(route) { reviewDestinations().single { it.route == route }.Render(actions) }
            }
        }
        compose.onNodeWithText("Lật thẻ").performClick()
        compose.onNodeWithText("xin chào").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { assertNull(navigation); route = "REVIEW-06" }
        compose.onNodeWithText("Lật thẻ").performClick()
        compose.onNodeWithText("Tốt").assertExists()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Tốt").assertExists()
        compose.runOnIdle { assertNull(navigation) }
        compose.onNodeWithContentDescription("Quay lại").performClick()
        compose.runOnIdle { assertTrue(back) }
    }
}
