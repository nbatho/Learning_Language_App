package com.example.languagelearning.feature.auth.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.feature.auth.AuthRoute
import com.example.languagelearning.feature.auth.AuthViewModel
import com.example.languagelearning.feature.auth.screens.GuestCatalogScreen
import com.example.languagelearning.feature.auth.screens.GuestCourse
import com.example.languagelearning.feature.auth.screens.GuestCourseScreen
import com.example.languagelearning.feature.auth.screens.GuestSampleScreen


object AuthRoutes {
    const val Welcome = "AUTH-01"
    const val ExploreCourses = "AUTH-02"
    const val GuestHsk = "AUTH-GUEST-HSK"
    const val GuestIelts = "AUTH-GUEST-IELTS"
    const val GuestHskSample = "AUTH-GUEST-HSK-SAMPLE"
    const val GuestIeltsSample = "AUTH-GUEST-IELTS-SAMPLE"
    const val Register = "AUTH-03"
    const val VerifyEmailAwaitingCode = "AUTH-04"
    const val Login = "AUTH-05"
    const val ResetPassword = "AUTH-06"
    const val VerifyEmailInvalidCode = "AUTH-07"
    const val ResetEmailSent = "AUTH-08"
    const val NewPassword = "AUTH-09"
}

val authScreens = listOf(
    ScreenDefinition(route = AuthRoutes.Welcome, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.ExploreCourses, feature = "auth", showBottomBar = false,
        destination = { actions, _ -> GuestCatalogScreen(actions) }),
    ScreenDefinition(route = AuthRoutes.Register, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.VerifyEmailAwaitingCode, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.Login, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.ResetPassword, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.VerifyEmailInvalidCode, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.ResetEmailSent, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.NewPassword, feature = "auth", showBottomBar = false),
) + GuestCourse.entries.flatMap { course ->
    listOf(
        ScreenDefinition(course.detailRoute, feature = "auth", showBottomBar = false,
            destination = { actions, _ -> GuestCourseScreen(course, actions) }),
        ScreenDefinition(course.sampleRoute, feature = "auth", showBottomBar = false,
            destination = { actions, _ -> GuestSampleScreen(course, actions) }),
    )
}

fun authDestinations(viewModel: AuthViewModel?) = authScreens.map { screen ->
    when {
        screen.destination != null -> screen
        viewModel != null -> screen.copy(destination = { actions, _ ->
            AuthRoute(screen.route, viewModel, actions)
        })
        else -> screen
    }
}
