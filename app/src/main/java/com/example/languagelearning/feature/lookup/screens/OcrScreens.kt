package com.example.languagelearning.feature.lookup.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes

/**
 * LOOKUP-04 / Đưa chữ vào khung / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=292-5895
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun CameraScanScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LookupRoutes.CameraScan, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CameraScanScreenPreview() {
    StudyChineseTheme { CameraScanScreen() }
}

/**
 * LOOKUP-05 / Chọn ảnh có chữ / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=292-5931
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun ChooseImageScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LookupRoutes.ChooseImage, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ChooseImageScreenPreview() {
    StudyChineseTheme { ChooseImageScreen() }
}

/**
 * LOOKUP-06 / Kiểm tra chữ nhận dạng / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=292-6002
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun OcrConfirmationScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LookupRoutes.OcrConfirmation, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun OcrConfirmationScreenPreview() {
    StudyChineseTheme { OcrConfirmationScreen() }
}

/**
 * LOOKUP-07 / Camera chưa được cho phép / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=292-6046
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun CameraPermissionScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(LookupRoutes.CameraPermission, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CameraPermissionScreenPreview() {
    StudyChineseTheme { CameraPermissionScreen() }
}
