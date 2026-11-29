package com.example.languagelearning.feature.profile.navigation

import com.example.languagelearning.core.preferences.AppSettings
import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.domain.repository.ProfileRepository
import com.example.languagelearning.domain.repository.NotificationRepository
import com.example.languagelearning.feature.profile.ProfileRoute
import com.example.languagelearning.feature.profile.ProfileViewModel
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
    ScreenDefinition(route = ProfileRoutes.ProfileHome, feature = "profile", showBottomBar = true),
    ScreenDefinition(route = ProfileRoutes.EditProfile, feature = "profile", showBottomBar = false),
    ScreenDefinition(route = ProfileRoutes.Notifications, feature = "profile", showBottomBar = false),
    ScreenDefinition(route = ProfileRoutes.NotificationPermission, feature = "profile", showBottomBar = false),
    ScreenDefinition(route = ProfileRoutes.DeviceData, feature = "profile", showBottomBar = false),
    ScreenDefinition(route = ProfileRoutes.Appearance, feature = "profile", showBottomBar = false),
    ScreenDefinition(route = ProfileRoutes.SignOut, feature = "profile", showBottomBar = false),
    ScreenDefinition(route = ProfileRoutes.ClearLocalDataConfirmation, feature = "profile", showBottomBar = false),
    ScreenDefinition(route = ProfileRoutes.LearningPreferences, feature = "profile", showBottomBar = false),
    ScreenDefinition(route = ProfileRoutes.Security, feature = "profile", showBottomBar = false),
)

fun profileDestinations(viewModel: ProfileViewModel, user: User?, settings: AppSettings,
    progress: PersonalProgressViewModel, repository: ProfileRepository, notifications: NotificationRepository,
    pushConfigured: Boolean, hasPushPermission: () -> Boolean) = profileScreens.map { screen ->
    screen.copy(destination = { actions, _ -> ProfileRoute(screen.route, actions, viewModel, user, settings,
        progress, repository, notifications, pushConfigured, hasPushPermission) })
}
