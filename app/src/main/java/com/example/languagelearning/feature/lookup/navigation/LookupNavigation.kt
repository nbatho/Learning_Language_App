package com.example.languagelearning.feature.lookup.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.feature.lookup.LookupHistoryRoute
import com.example.languagelearning.feature.lookup.LookupAddedRoute
import com.example.languagelearning.feature.lookup.AddedLookupWord
import com.example.languagelearning.feature.lookup.LookupSearchRoute
import com.example.languagelearning.feature.lookup.LookupImageRoute
import com.example.languagelearning.feature.lookup.LookupOcrConfirmationRoute
import com.example.languagelearning.feature.lookup.LookupViewModel
import com.example.languagelearning.feature.lookup.WordDetailsRoute
import com.example.languagelearning.feature.review.flashcardRoute


object LookupRoutes {
    const val LookupHomeChinese = "LOOKUP-01"
    const val LookupResults = "LOOKUP-02"
    const val WordChinese = "LOOKUP-03"
    const val CameraScan = "LOOKUP-04"
    const val ChooseImage = "LOOKUP-05"
    const val OcrConfirmation = "LOOKUP-06"
    const val CameraPermission = "LOOKUP-07"
    const val SearchHistoryAvailable = "LOOKUP-08"
    const val CardAddedChinese = "LOOKUP-09"
    const val LookupHomeEnglish = "LOOKUP-11"
    const val WordEnglish = "LOOKUP-12"
    const val CardAddedEnglish = "LOOKUP-13"
    const val SearchHistoryEmpty = "LOOKUP-HISTORY-EMPTY"
    const val HistoryResults = "LOOKUP-HISTORY-RESULTS"
}

val lookupScreens = listOf(
    ScreenDefinition(route = LookupRoutes.LookupHomeChinese, feature = "lookup", showBottomBar = true),
    ScreenDefinition(route = LookupRoutes.LookupResults, feature = "lookup", showBottomBar = true),
    ScreenDefinition(route = LookupRoutes.WordChinese, feature = "lookup", showBottomBar = true),
    ScreenDefinition(route = LookupRoutes.CameraScan, feature = "lookup", showBottomBar = false),
    ScreenDefinition(route = LookupRoutes.ChooseImage, feature = "lookup", showBottomBar = false),
    ScreenDefinition(route = LookupRoutes.OcrConfirmation, feature = "lookup", showBottomBar = false),
    ScreenDefinition(route = LookupRoutes.SearchHistoryAvailable, feature = "lookup", showBottomBar = true),
    ScreenDefinition(route = LookupRoutes.CardAddedChinese, feature = "lookup", showBottomBar = false),
    ScreenDefinition(route = LookupRoutes.LookupHomeEnglish, feature = "lookup", showBottomBar = true),
    ScreenDefinition(route = LookupRoutes.WordEnglish, feature = "lookup", showBottomBar = true),
    ScreenDefinition(route = LookupRoutes.CardAddedEnglish, feature = "lookup", showBottomBar = false),
    ScreenDefinition(route = LookupRoutes.SearchHistoryEmpty, feature = "lookup", showBottomBar = true),
    ScreenDefinition(route = LookupRoutes.HistoryResults, feature = "lookup", showBottomBar = true),
)

/** [reviewEnabled] shows "Thêm vào ôn tập" on the word page; [courseId] scopes the SRS checks. */
fun lookupDestinations(viewModel: LookupViewModel, courseId: String? = null, reviewEnabled: Boolean = false,
    learningLanguage: String = "zh", ocrEnabled: Boolean = false,
    onReviewAdded: ((AddedLookupWord) -> Unit)? = null) = lookupScreens.map { screen ->
    when (screen.route) {
        LookupRoutes.LookupHomeChinese, LookupRoutes.LookupHomeEnglish ->
            screen.copy(destination = { actions, _ -> LookupSearchRoute(viewModel, actions, results = false,
                reviewEnabled = reviewEnabled, courseId = courseId, learningLanguage = learningLanguage, ocrEnabled = ocrEnabled) })
        LookupRoutes.CameraScan, LookupRoutes.ChooseImage -> screen.copy(destination = { actions, _ ->
            LookupImageRoute(viewModel, actions, camera = screen.route == LookupRoutes.CameraScan, courseId, learningLanguage)
        })
        LookupRoutes.OcrConfirmation -> screen.copy(destination = { actions, _ -> LookupOcrConfirmationRoute(viewModel, actions) })
        LookupRoutes.LookupResults, LookupRoutes.HistoryResults ->
            screen.copy(destination = { actions, _ -> LookupSearchRoute(viewModel, actions, results = true,
                fromHistory = screen.route == LookupRoutes.HistoryResults) })
        LookupRoutes.WordChinese, LookupRoutes.WordEnglish -> screen.copy(destination = { actions, arguments ->
            WordDetailsRoute(viewModel, actions, courseId, reviewEnabled, arguments.lexemeId, learningLanguage)
        })
        LookupRoutes.SearchHistoryAvailable, LookupRoutes.SearchHistoryEmpty ->
            screen.copy(destination = { actions, _ -> LookupHistoryRoute(viewModel, actions) })
        LookupRoutes.CardAddedChinese, LookupRoutes.CardAddedEnglish -> screen.copy(destination = { actions, _ ->
            LookupAddedRoute(viewModel, actions, onReviewAdded?.let { startReview ->
                { word -> startReview(word); actions.replace(flashcardRoute(word.lexeme.languageCode)) }
            })
        })
        else -> screen
    }
}
