package com.example.languagelearning.feature.profile.navigation

import com.example.languagelearning.core.preferences.AppSettings
import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.domain.repository.ProfileRepository
import com.example.languagelearning.domain.repository.NotificationRepository
import com.example.languagelearning.feature.profile.ProfileRoute
import com.example.languagelearning.feature.profile.ProfileViewModel
import com.example.languagelearning.feature.profile.screens.*
import com.example.languagelearning.feature.progress.PersonalProgressViewModel


object ProfileRoutes {
    const val ProfileHome = "PROFILE-01"
    const val EditProfile = "PROFILE-02"
    const val Notifications = "PROFILE-03"
    const val NotificationPermission = "PROFILE-04"
    const val DeviceData = "PROFILE-05"
    const val Appearance = "PROFILE-06"
    const val SignOut = "PROFILE-07"
    const val ClearLocalDataConfirmation = "PROFILE-08"
    const val ClearLocalDataComplete = "PROFILE-09"
    const val LearningPreferences = "PROFILE-10"
    /** Native screen without a Figma frame, like PROFILE-10. */
    const val Security = "PROFILE-11"
}

val profileScreens = listOf(
    ScreenDefinition(route = ProfileRoutes.ProfileHome, title = "Góc học tập của An", feature = "profile", showBottomBar = true) { ProfileHomeScreen(it) },
    ScreenDefinition(route = ProfileRoutes.EditProfile, title = "Thông tin cá nhân", feature = "profile", showBottomBar = false) { EditProfileScreen(it) },
    ScreenDefinition(route = ProfileRoutes.Notifications, title = "Nhắc học vừa đủ", feature = "profile", showBottomBar = false) { NotificationsScreen(it) },
    ScreenDefinition(route = ProfileRoutes.NotificationPermission, title = "Quyền chưa bật", feature = "profile", showBottomBar = false) { NotificationPermissionScreen(it) },
    ScreenDefinition(route = ProfileRoutes.DeviceData, title = "Dữ liệu trên thiết bị", feature = "profile", showBottomBar = false) { DeviceDataScreen(it) },
    ScreenDefinition(route = ProfileRoutes.Appearance, title = "Giao diện của bạn", feature = "profile", showBottomBar = false) { AppearanceScreen(it) },
    ScreenDefinition(route = ProfileRoutes.SignOut, title = "Đăng xuất tài khoản?", feature = "profile", showBottomBar = false) { SignOutScreen(it) },
    ScreenDefinition(route = ProfileRoutes.ClearLocalDataConfirmation, title = "Xóa dữ liệu cục bộ?", feature = "profile", showBottomBar = false) { ClearLocalDataScreen(it, state = ClearLocalDataState.Confirmation) },
    ScreenDefinition(route = ProfileRoutes.ClearLocalDataComplete, title = "Đã xóa dữ liệu cục bộ", feature = "profile", showBottomBar = false) { ClearLocalDataScreen(it, state = ClearLocalDataState.Complete) },
    ScreenDefinition(route = ProfileRoutes.LearningPreferences, title = "Tùy chọn học", feature = "profile", showBottomBar = false) { actions ->
        LearningPreferencesScreen(com.example.languagelearning.feature.profile.ProfileUiState(), actions, {}, {}, {})
    },
    ScreenDefinition(route = ProfileRoutes.Security, title = "Bảo mật", feature = "profile", showBottomBar = false) { actions ->
        SecurityScreen(com.example.languagelearning.feature.profile.ChangePasswordUiState(), actions, {}, {}, {}, {})
    },
)

fun profileDestinations(viewModel: ProfileViewModel, user: User?, settings: AppSettings,
    progress: PersonalProgressViewModel, repository: ProfileRepository, notifications: NotificationRepository,
    pushConfigured: Boolean, hasPushPermission: () -> Boolean) = profileScreens.filterNot { it.route == ProfileRoutes.ClearLocalDataComplete }.map { screen ->
    screen.copy(destination = { actions, _ -> ProfileRoute(screen.route, actions, viewModel, user, settings,
        progress, repository, notifications, pushConfigured, hasPushPermission) })
}
