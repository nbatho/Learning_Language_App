package com.example.languagelearning.feature.profile.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.profile.screens.*

val profileScreens = listOf(
    ScreenEntry("PROFILE-01", "Góc học tập của An", "profile", true) { ProfileHomeScreen(it) },
    ScreenEntry("PROFILE-02", "Thông tin cá nhân", "profile", false) { EditProfileScreen(it) },
    ScreenEntry("PROFILE-03", "Nhắc học vừa đủ", "profile", false) { NotificationsScreen(it) },
    ScreenEntry("PROFILE-04", "Quyền chưa bật", "profile", false) { NotificationPermissionScreen(it) },
    ScreenEntry("PROFILE-05", "Dữ liệu trên thiết bị", "profile", false) { DeviceDataScreen(it) },
    ScreenEntry("PROFILE-06", "Giao diện của bạn", "profile", false) { AppearanceScreen(it) },
    ScreenEntry("PROFILE-07", "Đăng xuất tài khoản?", "profile", false) { SignOutScreen(it) },
    ScreenEntry("PROFILE-08", "Xóa dữ liệu cục bộ?", "profile", false) { ClearLocalDataScreen(it, state = ClearLocalDataState.Confirmation) },
    ScreenEntry("PROFILE-09", "Đã xóa dữ liệu cục bộ", "profile", false) { ClearLocalDataScreen(it, state = ClearLocalDataState.Complete) },
    ScreenEntry("PROFILE-10", "Tùy chọn học", "profile", false) { actions ->
        LearningPreferencesScreen(com.example.languagelearning.feature.profile.ProfileUiState(), actions, {}, {}, {})
    },
)
