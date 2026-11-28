package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import android.text.format.Formatter
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.files.LocalDataInfo
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes

/** Dữ liệu trên thiết bị */
@Composable
fun DeviceDataScreen(actions: ScreenActions = ScreenActions.Preview, data: LocalDataInfo = LocalDataInfo()) {
    val size = Formatter.formatShortFileSize(LocalContext.current, data.bytes)
    V2Screen(ProfileRoutes.DeviceData, actions, V2Bindings(texts = mapOf(
        "2 nháp" to "${data.writingSessions} lượt", "3 bản ghi" to "Luyện viết",
        "18" to "0", "Cập nhật lúc 08:30" to "${data.files} tệp · $size",
        "Cache" to "Dữ liệu đã lưu",
        "Dùng khi ngoại tuyến." to "Dữ liệu lưu riêng cho tài khoản này.",
    )))
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun DeviceDataScreenPreview() {
    StudyChineseTheme { DeviceDataScreen() }
}
