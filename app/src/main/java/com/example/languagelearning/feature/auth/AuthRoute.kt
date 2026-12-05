package com.example.languagelearning.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.security.GoogleAccount
import com.example.languagelearning.core.ui.components.OperationStatus
import com.example.languagelearning.core.ui.components.StudyField
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.feature.auth.navigation.AuthRoutes
import com.example.languagelearning.feature.auth.screens.*

/** Account operations live next to their UI; the app supplies the shared ViewModel. */
@Composable
internal fun AuthRoute(route: String, viewModel: AuthViewModel, actions: ScreenActions) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    val google = { viewModel.google { GoogleAccount.credential(context) } }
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

    val email = state.googleLinkEmail
    if (email != null && (route == AuthRoutes.Login || route == AuthRoutes.Register)) {
        AlertDialog(
            onDismissRequest = viewModel::cancelGoogleLink,
            title = { Text(stringResource(R.string.auth_google_link_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.auth_google_link_prompt, email))
                    StudyField(
                        stringResource(R.string.auth_google_link_password), "", "", state.password, viewModel::password,
                        password = true, error = state.passwordError, enabled = !state.busy,
                        onImeAction = viewModel::confirmGoogleLink,
                    )
                    OperationStatus(state.error, null)
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::confirmGoogleLink, enabled = !state.busy) {
                    Text(stringResource(R.string.auth_google_link_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelGoogleLink, enabled = !state.busy) {
                    Text(stringResource(R.string.auth_google_link_cancel))
                }
            },
        )
    }
}
