package com.example.languagelearning.feature.lookup.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.lookup.screens.*

val lookupScreens = listOf(
    ScreenEntry("LOOKUP-01", "Một từ mới, một khám phá.", "lookup", true) { LookupHomeScreen(it, state = LookupLanguage.Chinese) },
    ScreenEntry("LOOKUP-02", "Kết quả tra cứu", "lookup", true) { LookupResultsScreen(it) },
    ScreenEntry("LOOKUP-03", "Từ mới của bạn", "lookup", true) { ChineseWordScreen(it) },
    ScreenEntry("LOOKUP-04", "Đưa chữ vào khung", "lookup", false) { CameraScanScreen(it) },
    ScreenEntry("LOOKUP-05", "Chọn ảnh có chữ", "lookup", false) { ChooseImageScreen(it) },
    ScreenEntry("LOOKUP-06", "Kiểm tra chữ nhận dạng", "lookup", false) { OcrConfirmationScreen(it) },
    ScreenEntry("LOOKUP-07", "Camera chưa được cho phép", "lookup", false) { CameraPermissionScreen(it) },
    ScreenEntry("LOOKUP-08", "Lịch sử tra cứu", "lookup", true) { SearchHistoryScreen(it, state = SearchHistoryState.Available) },
    ScreenEntry("LOOKUP-09", "Đã thêm thẻ", "lookup", false) { CardAddedScreen(it, state = AddedCardLanguage.Chinese) },
    ScreenEntry("LOOKUP-10", "Chưa có từ này", "lookup", false) { WordNotFoundScreen(it) },
    ScreenEntry("LOOKUP-11", "Khám phá từ mới", "lookup", true) { LookupHomeScreen(it, state = LookupLanguage.English) },
    ScreenEntry("LOOKUP-12", "library", "lookup", true) { EnglishWordScreen(it) },
    ScreenEntry("LOOKUP-13", "Đã thêm thẻ tiếng Anh", "lookup", false) { CardAddedScreen(it, state = AddedCardLanguage.English) },
    ScreenEntry("LOOKUP-HISTORY-EMPTY", "empty", "lookup", true) { SearchHistoryScreen(it, state = SearchHistoryState.Empty) },
    ScreenEntry("LOOKUP-HISTORY-RESULTS", "xuéxí", "lookup", true) { HistoryResultsScreen(it) },
)
