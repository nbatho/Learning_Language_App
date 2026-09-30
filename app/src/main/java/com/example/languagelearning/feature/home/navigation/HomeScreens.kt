package com.example.languagelearning.feature.home.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.home.screens.*

val homeScreens = listOf(
    ScreenEntry("HOME-01", "Chào buổi sáng, An", "home", true) { HomeScreen(it) },
    ScreenEntry("HOME-02", "Một bước gần hơn", "home", true) { HomeScreen(it, ielts = true) },
)
