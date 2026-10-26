package com.example.languagelearning.feature.auth.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.auth.navigation.AuthRoutes

/** Học mỗi ngày. Tiến xa hơn. */
@Composable
fun WelcomeScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(AuthRoutes.Welcome, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun WelcomeScreenPreview() {
    StudyChineseTheme { WelcomeScreen() }
}
