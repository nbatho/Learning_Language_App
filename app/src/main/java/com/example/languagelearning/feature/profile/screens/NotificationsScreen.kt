package com.example.languagelearning.feature.profile.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes

@Composable
fun NotificationsScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(ProfileRoutes.Notifications, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun NotificationsScreenPreview() {
    StudyChineseTheme { NotificationsScreen() }
}
