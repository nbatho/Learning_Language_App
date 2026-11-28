package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import android.text.format.Formatter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.theme.StudyColor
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
    StudyScreen(footer = {
        StudyButton(stringResource(R.string.v2_profile_05_013), {
            actions.navigate(ProfileRoutes.ClearLocalDataConfirmation)
        }, background = StudyColor.Surface)
    }) {
        V2TopBar(stringResource(R.string.v2_profile_05_001), stringResource(R.string.v2_profile_05_002), actions.back)
        StudyPanel(color = StudyColor.Surface) {
            StudyStat(R.string.device_practice_count, stringResource(R.string.device_practice_value, data.writingSessions))
            StudyStat(R.string.device_saved_files, stringResource(R.string.device_files_size, data.files, size))
        }
        StudyText(stringResource(R.string.v2_profile_05_012), color = StudyColor.Muted)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun DeviceDataScreenPreview() {
    StudyChineseTheme { DeviceDataScreen() }
}

@Composable
private fun StudyStat(label: Int, value: String) {
    StudyText(stringResource(label), color = StudyColor.Muted)
    StudyText(value, size = 20)
}
