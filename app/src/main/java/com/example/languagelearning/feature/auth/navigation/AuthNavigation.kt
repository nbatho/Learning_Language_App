package com.example.languagelearning.feature.auth.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.feature.auth.AuthRoute
import com.example.languagelearning.feature.auth.AuthViewModel
import com.example.languagelearning.feature.auth.screens.*
import com.example.languagelearning.feature.course.CourseRoute
import com.example.languagelearning.feature.course.CourseViewModel

/** Stable Figma IDs, named by destination meaning. */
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
    ScreenDefinition(route = AuthRoutes.Welcome, title = "Học mỗi ngày. Tiến xa hơn.", feature = "auth", showBottomBar = false) { WelcomeScreen(it) },
    ScreenDefinition(route = AuthRoutes.ExploreCourses, title = "Khám phá khóa học", feature = "auth", showBottomBar = true) { ExploreCoursesScreen(it) },
    ScreenDefinition(route = AuthRoutes.Register, title = "Tạo tài khoản", feature = "auth", showBottomBar = false) { RegisterScreen(it) },
    ScreenDefinition(route = AuthRoutes.VerifyEmailAwaitingCode, title = "Xác minh email", feature = "auth", showBottomBar = false) { VerifyEmailScreen(it, state = EmailVerificationState.AwaitingCode) },
    ScreenDefinition(route = AuthRoutes.Login, title = "Chào mừng trở lại", feature = "auth", showBottomBar = false) { LoginScreen(it) },
    ScreenDefinition(route = AuthRoutes.ResetPassword, title = "Khôi phục mật khẩu", feature = "auth", showBottomBar = false) { ResetPasswordScreen(it) },
    ScreenDefinition(route = AuthRoutes.VerifyEmailInvalidCode, title = "Mã chưa hợp lệ", feature = "auth", showBottomBar = false) { VerifyEmailScreen(it, state = EmailVerificationState.InvalidCode) },
    ScreenDefinition(route = AuthRoutes.ResetEmailSent, title = "Kiểm tra email", feature = "auth", showBottomBar = false) { ResetEmailSentScreen(it) },
    ScreenDefinition(route = AuthRoutes.NewPassword, title = "Đặt mật khẩu mới", feature = "auth", showBottomBar = false) { NewPasswordScreen(it) },
)

fun authDestinations(viewModel: AuthViewModel?, course: CourseViewModel?, authenticated: Boolean,
    onChooseCourse: (Course) -> Unit) = authScreens.map { screen ->
    when {
        screen.route == AuthRoutes.ExploreCourses && course != null -> screen.copy(destination = { actions, arguments ->
            CourseRoute(screen.route, arguments, authenticated, course, actions, onChooseCourse)
        })
        viewModel != null -> screen.copy(destination = { actions, _ ->
            AuthRoute(screen.route, viewModel, actions) { screen.content(actions) }
        })
        else -> screen
    }
}
