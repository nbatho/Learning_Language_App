package com.example.languagelearning.app.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.core.preferences.AppTheme
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.feature.auth.AuthViewModel
import com.example.languagelearning.feature.profile.ProfileViewModel
import kotlinx.coroutines.launch

data class ResetRequest(val token: String?, val receivedAt: Long = System.nanoTime())

@Composable
fun AccountApp(container: AppContainer, reset: ResetRequest?, onResetHandled: () -> Unit) {
    val auth: AuthViewModel = viewModel(factory = viewModelFactory { initializer { AuthViewModel(container.auth) } })
    val profile: ProfileViewModel = viewModel(factory = viewModelFactory { initializer { ProfileViewModel(container) } })
    val session by container.session.state.collectAsStateWithLifecycle()
    val theme by container.settings.theme.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var resetMode by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { container.session.restore() }
    LaunchedEffect(reset) {
        if (reset != null) { resetMode = true; auth.openReset(reset.token); onResetHandled() }
    }
    StudyChineseTheme(darkTheme = when (theme) { AppTheme.System -> isSystemInDarkTheme(); AppTheme.Light -> false; AppTheme.Dark -> true }) {
        if (!resetMode && (session.loading || session.error != null)) {
            StudyScreen {
                StudyHeader("Study Chinese", "Kiểm tra phiên đăng nhập", "")
                if (session.loading) CircularProgressIndicator()
                else {
                    OperationStatus(session.error, null)
                    StudyButton("Thử lại", { scope.launch { container.session.restore() } })
                    StudyButton("Đăng nhập lại", { container.session.clear() })
                }
            }
        } else StudyChineseApp(if (resetMode) "AUTH-09" else if (session.user != null)
            (if (session.user?.preferredLanguage == "en") "HOME-02" else "HOME-01") else "AUTH-01", container, auth, profile)
    }
}
