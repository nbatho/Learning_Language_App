package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes

/**
 * PROFILE-04 / Quyền chưa bật / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8887
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun NotificationPermissionScreen(actions: ScreenActions = ScreenActions.Preview, onSettings: () -> Unit = {}) {
    V2Screen(ProfileRoutes.NotificationPermission, actions, V2Bindings(handlers = mapOf(
        "List / Mở Cài đặt thiết bị" to onSettings, "CTA / Về cài đặt" to { actions.navigate(ProfileRoutes.Notifications) },
    )))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun NotificationPermissionScreenPreview() {
    StudyChineseTheme { NotificationPermissionScreen() }
}
