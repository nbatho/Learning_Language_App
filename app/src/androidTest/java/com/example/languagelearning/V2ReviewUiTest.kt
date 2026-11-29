package com.example.languagelearning

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.languagelearning.app.navigation.StudyChineseApp
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.domain.model.ReviewCard
import com.example.languagelearning.domain.model.ReviewDayCount
import com.example.languagelearning.domain.model.ReviewFilter
import com.example.languagelearning.domain.model.ReviewFilterOption
import com.example.languagelearning.domain.model.ReviewFilterOptions
import com.example.languagelearning.feature.review.ReviewFilterForm
import com.example.languagelearning.feature.review.ReviewTab
import com.example.languagelearning.feature.review.ReviewUiState
import com.example.languagelearning.feature.review.navigation.ReviewRoutes
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class V2ReviewUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun academicReviewUsesLiveCardCountsAndStartsTheEnglishSession() {
        val card = ReviewCard("card", "word", "2020-01-01T00:00:00Z", version = 1, ease = 2.5)
        val state = ReviewUiState(languageCode = "en", loaded = true, dueCount = 1,
            queue = listOf(card), savedCount = 1)
        var destination: String? = null
        compose.setContent {
            StudyChineseTheme {
                ReviewTab(state, ScreenActions(navigate = { destination = it }), vocabularyEnabled = true,
                    gamesEnabled = true, onRetry = {}, onSync = {})
            }
        }
        compose.onNodeWithText("1 thẻ học thuật").assertExists()
        compose.onNodeWithText("1 thẻ đã lưu").assertExists()
        compose.onNodeWithText("Bắt đầu ôn 1 thẻ").performClick()
        compose.runOnIdle { assertEquals(ReviewRoutes.FlashcardFrontEnglish, destination) }
    }

    @Test fun completedReviewShowsTheEmptyStateAndHidesTheStartButton() {
        compose.setContent {
            StudyChineseTheme {
                ReviewTab(ReviewUiState(loaded = true), ScreenActions.Preview, vocabularyEnabled = true,
                    gamesEnabled = true, onRetry = {}, onSync = {})
            }
        }
        compose.onNodeWithText("Hôm nay bạn đã ôn xong!").assertIsDisplayed()
        compose.onNodeWithText("Học từ mới theo chủ đề").assertExists()
        compose.onNodeWithText("Chơi trò chơi từ vựng").assertExists()
        compose.onNodeWithText("Câu ngữ pháp cần luyện lại").assertDoesNotExist()
        compose.onNodeWithText("Ngữ pháp theo trình độ").assertDoesNotExist()
        compose.onNodeWithText("Bắt đầu ôn", substring = true).assertDoesNotExist()
    }

    @Test fun filterAppliesTheSelectedCourseAndTopicWithTheRefreshedCount() {
        val course = ReviewFilterOption("course", "HSK cấp 1")
        val topic = ReviewFilterOption("topic", "Chào hỏi")
        var applied: ReviewFilter? = null
        compose.setContent {
            StudyChineseTheme {
                ReviewFilterForm(ReviewFilter(), "zh", null, onBack = {},
                    loadOptions = { ReviewFilterOptions(listOf(course), listOf(topic)) },
                    loadCount = { if (it.course == course && it.topic == topic) 6 else 12 },
                    onApply = { applied = it })
            }
        }
        compose.waitUntil(5_000) { compose.onAllNodesWithText(course.title).fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText(course.title).performScrollTo().performClick()
        compose.onNodeWithText(topic.title).performScrollTo().performClick()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Áp dụng · 6 thẻ").fetchSemanticsNodes().size == 1 }
        compose.onNodeWithText("Áp dụng · 6 thẻ").performClick()
        compose.runOnIdle { assertEquals(ReviewFilter(course, topic), applied) }
    }

    @Test fun forecastShowsAllSevenServerCountsIncludingZeroAndCountsAboveTheQueueLimit() {
        val today = LocalDate.of(2026, 11, 28)
        val counts = listOf(63, 0, 5, 7, 4, 2, 9)
        val state = ReviewUiState(loaded = true, dueCount = 62, dailyCounts = counts.mapIndexed { index, count ->
            ReviewDayCount(today.plusDays(index.toLong()).toString(), count)
        })
        compose.setContent {
            StudyChineseTheme {
                ReviewTab(state, ScreenActions.Preview, vocabularyEnabled = false, gamesEnabled = false,
                    onRetry = {}, onSync = {})
            }
        }
        compose.onNodeWithText("7 ngày tới").performScrollTo().assertIsDisplayed()
        counts.forEach { compose.onNodeWithText(it.toString()).assertIsDisplayed() }
    }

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
