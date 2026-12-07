package com.example.languagelearning.feature.review.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.feature.review.FlashcardSessionRoute
import com.example.languagelearning.feature.review.ReviewHomeRoute
import com.example.languagelearning.feature.review.ReviewFiltersRoute
import com.example.languagelearning.feature.review.ReviewCardsRoute
import com.example.languagelearning.feature.review.ReviewCardsViewModel
import com.example.languagelearning.feature.review.ReviewResultRoute
import com.example.languagelearning.feature.review.ReviewViewModel


object ReviewRoutes {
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
    ScreenDefinition(route = ReviewRoutes.ReviewHome, feature = "review", showBottomBar = true),
    ScreenDefinition(route = ReviewRoutes.FlashcardFrontChinese, feature = "review", showBottomBar = false),
    ScreenDefinition(route = ReviewRoutes.FlashcardBackChinese, feature = "review", showBottomBar = false),
    ScreenDefinition(route = ReviewRoutes.ReviewResult, feature = "review", showBottomBar = false),
    ScreenDefinition(route = ReviewRoutes.ReviewFilters, feature = "review", showBottomBar = false),
    ScreenDefinition(route = ReviewRoutes.FlashcardFrontEnglish, feature = "review", showBottomBar = false),
    ScreenDefinition(route = ReviewRoutes.ManageCards, feature = "review", showBottomBar = true),
    ScreenDefinition(route = ReviewRoutes.FlashcardBackEnglish, feature = "review", showBottomBar = false),
    ScreenDefinition(route = ReviewRoutes.AcademicReview, feature = "review", showBottomBar = true),
)

private val flashcardRoutes = setOf(ReviewRoutes.FlashcardFrontChinese, ReviewRoutes.FlashcardBackChinese,
    ReviewRoutes.FlashcardFrontEnglish, ReviewRoutes.FlashcardBackEnglish)

/**
 * Backend-driven review sessions and their filters share [viewModel]; card management uses [cards].
 */
fun reviewDestinations(viewModel: ReviewViewModel, vocabularyEnabled: Boolean, cards: ReviewCardsViewModel? = null,
    gamesEnabled: Boolean = false, grammarEnabled: Boolean = false) = reviewScreens.map { screen ->
    when (screen.route) {
        ReviewRoutes.ReviewHome, ReviewRoutes.AcademicReview -> screen.copy(destination = { actions, _ ->
            ReviewHomeRoute(viewModel, actions, vocabularyEnabled, gamesEnabled, grammarEnabled)
        })
        in flashcardRoutes -> screen.copy(destination = { actions, _ -> FlashcardSessionRoute(viewModel, actions) })
        ReviewRoutes.ReviewResult -> screen.copy(destination = { actions, _ -> ReviewResultRoute(viewModel, actions) })
        ReviewRoutes.ReviewFilters -> screen.copy(destination = { actions, _ -> ReviewFiltersRoute(viewModel, actions) })
        ReviewRoutes.ManageCards -> if (cards == null) screen
            else screen.copy(destination = { actions, _ -> ReviewCardsRoute(cards, actions, viewModel) })
        else -> screen
    }
}
