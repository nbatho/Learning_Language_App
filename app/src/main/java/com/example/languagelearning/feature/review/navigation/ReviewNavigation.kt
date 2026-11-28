package com.example.languagelearning.feature.review.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.domain.model.Exercise
import com.example.languagelearning.feature.review.FlashcardSessionRoute
import com.example.languagelearning.feature.review.ReviewHomeRoute
import com.example.languagelearning.feature.review.ReviewFiltersRoute
import com.example.languagelearning.feature.review.ReviewCardsRoute
import com.example.languagelearning.feature.review.ReviewCardsViewModel
import com.example.languagelearning.feature.review.ReviewResultRoute
import com.example.languagelearning.feature.review.ReviewViewModel
import com.example.languagelearning.feature.review.screens.*


object ReviewRoutes {
    const val ReviewEmpty = "REVIEW-EMPTY"
    const val ReviewSyncError = "REVIEW-SYNC-ERROR"
    const val ReviewHome = "REVIEW-01"
    const val FlashcardFrontChinese = "REVIEW-02"
    const val FlashcardBackChinese = "REVIEW-03"
    const val ReviewResult = "REVIEW-04"
    const val ReviewFilters = "REVIEW-05"
    const val FlashcardFrontEnglish = "REVIEW-06"
    const val ManageCards = "REVIEW-07"
    const val FlashcardBackEnglish = "REVIEW-08"
    const val AcademicReview = "REVIEW-09"
}

val reviewScreens = listOf(
    ScreenDefinition(route = ReviewRoutes.ReviewEmpty, title = "Đã ôn hết thẻ hôm nay", feature = "review", showBottomBar = true) { V2Screen(ReviewRoutes.ReviewEmpty, it) },
    ScreenDefinition(route = ReviewRoutes.ReviewSyncError, title = "Chưa lưu được kết quả", feature = "review", showBottomBar = false) { V2Screen(ReviewRoutes.ReviewSyncError, it) },
    ScreenDefinition(route = ReviewRoutes.ReviewHome, title = "Đến lúc ôn lại", feature = "review", showBottomBar = true) { ReviewHomeScreen(it) },
    ScreenDefinition(route = ReviewRoutes.FlashcardFrontChinese, title = "Bạn còn nhớ chứ?", feature = "review", showBottomBar = false) { FlashcardScreen(it, state = FlashcardFace.Front) },
    ScreenDefinition(route = ReviewRoutes.FlashcardBackChinese, title = "Bạn nhớ đến đâu?", feature = "review", showBottomBar = false) { FlashcardScreen(it, state = FlashcardFace.Back) },
    ScreenDefinition(route = ReviewRoutes.ReviewResult, title = "Thêm một bước tiến", feature = "review", showBottomBar = false) { ReviewResultScreen(it) },
    ScreenDefinition(route = ReviewRoutes.ReviewFilters, title = "Lọc thẻ ôn", feature = "review", showBottomBar = false) { ReviewFiltersScreen(it) },
    ScreenDefinition(route = ReviewRoutes.FlashcardFrontEnglish, title = "Ready to remember?", feature = "review", showBottomBar = false) { FlashcardScreen(it, state = FlashcardFace.Front, language = ReviewLanguage.English) },
    ScreenDefinition(route = ReviewRoutes.ManageCards, title = "Thẻ của bạn", feature = "review", showBottomBar = true) { ManageCardsScreen(it) },
    ScreenDefinition(route = ReviewRoutes.FlashcardBackEnglish, title = "How well did you remember?", feature = "review", showBottomBar = false) { FlashcardScreen(it, state = FlashcardFace.Back, language = ReviewLanguage.English) },
    ScreenDefinition(route = ReviewRoutes.AcademicReview, title = "Ôn từ học thuật", feature = "review", showBottomBar = true) { AcademicReviewScreen(it) },
)

fun reviewDestinations() = reviewScreens.map { screen ->
    when (screen.route) {
        ReviewRoutes.FlashcardFrontChinese, ReviewRoutes.FlashcardBackChinese, ReviewRoutes.FlashcardFrontEnglish, ReviewRoutes.FlashcardBackEnglish -> screen.copy(destination = { actions, _ ->
            FlashcardRoute(
                if (screen.route in setOf(ReviewRoutes.FlashcardFrontEnglish, ReviewRoutes.FlashcardBackEnglish)) ReviewLanguage.English else ReviewLanguage.Chinese,
                if (screen.route in setOf(ReviewRoutes.FlashcardBackChinese, ReviewRoutes.FlashcardBackEnglish)) FlashcardFace.Back else FlashcardFace.Front,
                actions)
        })
        else -> screen
    }
}

private val flashcardRoutes = setOf(ReviewRoutes.FlashcardFrontChinese, ReviewRoutes.FlashcardBackChinese,
    ReviewRoutes.FlashcardFrontEnglish, ReviewRoutes.FlashcardBackEnglish)

/**
 * Backend-driven review sessions and their filters share [viewModel]; card management uses [cards].
 */
fun reviewDestinations(viewModel: ReviewViewModel, grammarEnabled: Boolean, vocabularyEnabled: Boolean,
    onGrammarExercise: (Exercise) -> Unit, cards: ReviewCardsViewModel? = null,
    gamesEnabled: Boolean = false) = reviewScreens.map { screen ->
    when (screen.route) {
        ReviewRoutes.ReviewHome, ReviewRoutes.AcademicReview -> screen.copy(destination = { actions, _ ->
            ReviewHomeRoute(viewModel, actions, grammarEnabled, vocabularyEnabled, gamesEnabled, onGrammarExercise)
        })
        in flashcardRoutes -> screen.copy(destination = { actions, _ -> FlashcardSessionRoute(viewModel, actions) })
        ReviewRoutes.ReviewResult -> screen.copy(destination = { actions, _ -> ReviewResultRoute(viewModel, actions) })
        ReviewRoutes.ReviewFilters -> screen.copy(destination = { actions, _ -> ReviewFiltersRoute(viewModel, actions) })
        ReviewRoutes.ManageCards -> if (cards == null) screen
            else screen.copy(destination = { actions, _ -> ReviewCardsRoute(cards, actions) })
        else -> screen
    }
}
