package com.example.languagelearning.feature.auth.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.auth.screens.*

val authScreens = listOf(
    ScreenEntry("AUTH-01", "Học mỗi ngày. Tiến xa hơn.", "auth", false) { WelcomeScreen(it) },
    ScreenEntry("AUTH-02", "Khám phá khóa học", "auth", true) { ExploreCoursesScreen(it) },
    ScreenEntry("AUTH-03", "Tạo tài khoản", "auth", false) { RegisterScreen(it) },
    ScreenEntry("AUTH-04", "Xác minh email", "auth", false) { VerifyEmailScreen(it, state = EmailVerificationState.AwaitingCode) },
    ScreenEntry("AUTH-05", "Chào mừng trở lại", "auth", false) { LoginScreen(it) },
    ScreenEntry("AUTH-06", "Khôi phục mật khẩu", "auth", false) { ResetPasswordScreen(it) },
    ScreenEntry("AUTH-07", "Mã chưa hợp lệ", "auth", false) { VerifyEmailScreen(it, state = EmailVerificationState.InvalidCode) },
    ScreenEntry("AUTH-08", "Kiểm tra email", "auth", false) { ResetEmailSentScreen(it) },
    ScreenEntry("AUTH-09", "Đặt mật khẩu mới", "auth", false) { NewPasswordScreen(it) },
)
