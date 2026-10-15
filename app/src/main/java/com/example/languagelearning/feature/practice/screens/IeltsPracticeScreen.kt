package com.example.languagelearning.feature.practice.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.runtime.Composable
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions

/** Figma PRACTICE-07, report 1.6. Writing and self-practice Speaking are separate. */
@Composable
fun IeltsPracticeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen("PRACTICE-07", actions)
}
