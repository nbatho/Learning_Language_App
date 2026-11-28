package com.example.languagelearning.feature.lookup.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.languagelearning.core.audio.openApplicationSettings
import com.example.languagelearning.core.ui.v2.V2Bindings
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes

/** Đưa chữ vào khung */
@Composable
fun CameraScanScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LookupRoutes.CameraScan, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CameraScanScreenPreview() {
    StudyChineseTheme { CameraScanScreen() }
}

/** Chọn ảnh có chữ */
@Composable
fun ChooseImageScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LookupRoutes.ChooseImage, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ChooseImageScreenPreview() {
    StudyChineseTheme { ChooseImageScreen() }
}

/** Kiểm tra chữ nhận dạng */
@Composable
fun OcrConfirmationScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LookupRoutes.OcrConfirmation, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun OcrConfirmationScreenPreview() {
    StudyChineseTheme { OcrConfirmationScreen() }
}

/** Camera chưa được cho phép */
@Composable
fun CameraPermissionScreen(actions: ScreenActions = ScreenActions.Preview) {
    val context = LocalContext.current
    V2Screen(LookupRoutes.CameraPermission, actions, V2Bindings(
        handlers = mapOf("Secondary / Hướng dẫn mở cài đặt" to context::openApplicationSettings),
    ))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CameraPermissionScreenPreview() {
    StudyChineseTheme { CameraPermissionScreen() }
}
