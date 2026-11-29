package com.example.languagelearning.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.core.security.GoogleAccount
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.feature.auth.navigation.AuthRoutes
import com.example.languagelearning.feature.auth.screens.*

/** Account operations live next to their UI; the app supplies the shared ViewModel. */
@Composable
internal fun AuthRoute(route: String, viewModel: AuthViewModel, actions: ScreenActions) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    val google = { viewModel.google { GoogleAccount.idToken(context) } }
    when (route) {
        AuthRoutes.Register -> RegisterScreen(actions, state, viewModel::name, viewModel::email,
            viewModel::password, viewModel::register, google, viewModel::resend)
        AuthRoutes.VerifyEmailAwaitingCode, AuthRoutes.VerifyEmailInvalidCode -> VerifyEmailScreen(actions,
            if (route == AuthRoutes.VerifyEmailInvalidCode) EmailVerificationState.InvalidCode else EmailVerificationState.AwaitingCode,
            state, viewModel::email, viewModel::code, viewModel::verify, viewModel::resend)
        AuthRoutes.Login -> LoginScreen(actions, state, viewModel::email, viewModel::password, viewModel::login, google)
        AuthRoutes.ResetPassword -> ResetPasswordScreen(actions, state, viewModel::email, viewModel::requestReset)
        AuthRoutes.NewPassword -> NewPasswordScreen(actions, state, viewModel::password, viewModel::confirm, viewModel::reset)
        AuthRoutes.Welcome -> WelcomeScreen(actions)
        AuthRoutes.ResetEmailSent -> ResetEmailSentScreen(actions)
    }
}
