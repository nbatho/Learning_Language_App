package com.example.languagelearning.feature.review.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.review.screens.*

val reviewScreens = listOf(
    ScreenEntry("REVIEW-01", "Đến lúc ôn lại", "review", true) { ReviewHomeScreen(it) },
    ScreenEntry("REVIEW-02", "Bạn còn nhớ chứ?", "review", false) { FlashcardScreen(it, state = FlashcardFace.Front) },
    ScreenEntry("REVIEW-03", "Bạn nhớ đến đâu?", "review", false) { FlashcardScreen(it, state = FlashcardFace.Back) },
    ScreenEntry("REVIEW-04", "Thêm một bước tiến", "review", false) { ReviewResultScreen(it) },
    ScreenEntry("REVIEW-05", "Lọc thẻ ôn", "review", false) { ReviewFiltersScreen(it) },
    ScreenEntry("REVIEW-06", "Ready to remember?", "review", false) { EnglishFlashcardScreen(it, state = EnglishFlashcardFace.Front) },
    ScreenEntry("REVIEW-07", "Thẻ của bạn", "review", true) { ManageCardsScreen(it) },
    ScreenEntry("REVIEW-08", "How well did you remember?", "review", false) { EnglishFlashcardScreen(it, state = EnglishFlashcardFace.Back) },
    ScreenEntry("REVIEW-09", "Ôn từ học thuật", "review", true) { AcademicReviewScreen(it) },
)
