package com.example.languagelearning.core.ui.navigation

import androidx.compose.runtime.Composable

data class ScreenEntry(
    val route: String,
    val title: String,
    val feature: String,
    val showTabs: Boolean,
    val content: @Composable (ScreenActions) -> Unit,
)
