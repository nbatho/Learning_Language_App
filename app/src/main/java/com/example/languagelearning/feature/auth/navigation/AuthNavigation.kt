package com.example.languagelearning.feature.auth.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.feature.auth.AuthRoute
import com.example.languagelearning.feature.auth.AuthViewModel
import com.example.languagelearning.feature.course.CourseRoute
import com.example.languagelearning.feature.course.CourseViewModel


object AuthRoutes {
    const val Welcome = "AUTH-01"
    const val ExploreCourses = "AUTH-02"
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
    ScreenDefinition(route = AuthRoutes.ExploreCourses, feature = "auth", showBottomBar = true),
    ScreenDefinition(route = AuthRoutes.Register, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.VerifyEmailAwaitingCode, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.Login, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.ResetPassword, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.VerifyEmailInvalidCode, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.ResetEmailSent, feature = "auth", showBottomBar = false),
    ScreenDefinition(route = AuthRoutes.NewPassword, feature = "auth", showBottomBar = false),
)

fun authDestinations(viewModel: AuthViewModel?, course: CourseViewModel, authenticated: Boolean,
    onChooseCourse: (Course) -> Unit) = authScreens.map { screen ->
    when {
        screen.route == AuthRoutes.ExploreCourses -> screen.copy(destination = { actions, arguments ->
            CourseRoute(screen.route, arguments, authenticated, course, actions, onChooseCourse)
        })
        viewModel != null -> screen.copy(destination = { actions, _ ->
            AuthRoute(screen.route, viewModel, actions)
        })
        else -> screen
    }
}
