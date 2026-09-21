package com.example.languagelearning.feature.progress.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.progress.screens.*

val progressScreens = listOf(
    ScreenEntry("PROGRESS-01", "Nhìn lại một tuần", "progress", true) { WeeklyProgressScreen(it) },
    ScreenEntry("PROGRESS-02", "Nhìn lại tháng này", "progress", true) { MonthlyProgressScreen(it) },
)
