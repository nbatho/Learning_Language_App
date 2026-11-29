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
import com.example.languagelearning.feature.lookup.screens.*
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
    const val WordNotFound = "LOOKUP-10"
    const val LookupHomeEnglish = "LOOKUP-11"
    const val WordEnglish = "LOOKUP-12"
    const val CardAddedEnglish = "LOOKUP-13"
    const val SearchHistoryEmpty = "LOOKUP-HISTORY-EMPTY"
    const val HistoryResults = "LOOKUP-HISTORY-RESULTS"
}

internal val prototypeOcrRoutes = setOf(LookupRoutes.CameraScan, LookupRoutes.ChooseImage,
    LookupRoutes.OcrConfirmation, LookupRoutes.CameraPermission)

val lookupScreens = listOf(
    ScreenDefinition(route = LookupRoutes.LookupHomeChinese, title = "Một từ mới, một khám phá.", feature = "lookup", showBottomBar = true) { LookupHomeScreen(it, state = LookupLanguage.Chinese) },
    ScreenDefinition(route = LookupRoutes.LookupResults, title = "Kết quả tra cứu", feature = "lookup", showBottomBar = true) { LookupResultsScreen(it) },
    ScreenDefinition(route = LookupRoutes.WordChinese, title = "Từ mới của bạn", feature = "lookup", showBottomBar = true) { WordDetailsScreen(it) },
    ScreenDefinition(route = LookupRoutes.CameraScan, title = "Đưa chữ vào khung", feature = "lookup", showBottomBar = false) { CameraScanScreen(it) },
    ScreenDefinition(route = LookupRoutes.ChooseImage, title = "Chọn ảnh có chữ", feature = "lookup", showBottomBar = false) { ChooseImageScreen(it) },
    ScreenDefinition(route = LookupRoutes.OcrConfirmation, title = "Kiểm tra chữ nhận dạng", feature = "lookup", showBottomBar = false) { OcrConfirmationScreen(it) },
    ScreenDefinition(route = LookupRoutes.CameraPermission, title = "Camera chưa được cho phép", feature = "lookup", showBottomBar = false) { CameraPermissionScreen(it) },
    ScreenDefinition(route = LookupRoutes.SearchHistoryAvailable, title = "Lịch sử tra cứu", feature = "lookup", showBottomBar = true) { SearchHistoryScreen(it, state = SearchHistoryState.Available) },
    ScreenDefinition(route = LookupRoutes.CardAddedChinese, title = "Đã thêm thẻ", feature = "lookup", showBottomBar = false) { CardAddedScreen(it, state = AddedCardLanguage.Chinese) },
    ScreenDefinition(route = LookupRoutes.WordNotFound, title = "Chưa có từ này", feature = "lookup", showBottomBar = false) { WordNotFoundScreen(it) },
    ScreenDefinition(route = LookupRoutes.LookupHomeEnglish, title = "Khám phá từ mới", feature = "lookup", showBottomBar = true) { LookupHomeScreen(it, state = LookupLanguage.English) },
    ScreenDefinition(route = LookupRoutes.WordEnglish, title = "library", feature = "lookup", showBottomBar = true) { WordDetailsScreen(it, language = LookupLanguage.English) },
    ScreenDefinition(route = LookupRoutes.CardAddedEnglish, title = "Đã thêm thẻ tiếng Anh", feature = "lookup", showBottomBar = false) { CardAddedScreen(it, state = AddedCardLanguage.English) },
    ScreenDefinition(route = LookupRoutes.SearchHistoryEmpty, title = "empty", feature = "lookup", showBottomBar = true) { SearchHistoryScreen(it, state = SearchHistoryState.Empty) },
    ScreenDefinition(route = LookupRoutes.HistoryResults, title = "xuéxí", feature = "lookup", showBottomBar = true) { LookupResultsScreen(it, source = LookupResultSource.History) },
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
