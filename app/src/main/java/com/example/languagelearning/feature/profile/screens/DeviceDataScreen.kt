package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.files.LocalDataInfo
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes

/**
 * PROFILE-05 / Dữ liệu trên thiết bị / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=297-8922
 * Presentation state/callbacks are supplied by the app; defaults are for Preview/catalog.
 */
@Composable
fun DeviceDataScreen(actions: ScreenActions = ScreenActions.Preview, data: LocalDataInfo = LocalDataInfo()) {
    V2Screen(ProfileRoutes.DeviceData, actions, V2Bindings(texts = mapOf(
        "2 nháp" to "${data.writingSessions} lượt", "3 bản ghi" to "Luyện viết · 0 audio",
        "18" to "0", "Cập nhật lúc 08:30" to "${data.files} tệp · ${data.bytes} byte",
        "Dùng khi ngoại tuyến." to "Dữ liệu lưu riêng cho tài khoản này.",
    )))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun DeviceDataScreenPreview() {
    StudyChineseTheme { DeviceDataScreen() }
}
