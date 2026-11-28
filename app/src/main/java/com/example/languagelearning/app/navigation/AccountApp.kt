package com.example.languagelearning.app.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.core.preferences.AppTheme
import com.example.languagelearning.core.notification.PushTaskAlert
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.feature.auth.AuthViewModel
import com.example.languagelearning.feature.auth.navigation.AuthRoutes
import com.example.languagelearning.feature.home.navigation.HomeRoutes
import com.example.languagelearning.feature.profile.ProfileViewModel
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.domain.error.AppException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ResetRequest(val token: String?, val receivedAt: Long = System.nanoTime())

@Composable
internal fun AccountApp(container: AppContainer, reset: ResetRequest?,
    pushAlert: PushTaskAlert? = null, onPushHandled: () -> Unit = {}, pushConfigured: Boolean = false,
    hasPushPermission: () -> Boolean = { false }, onResetHandled: () -> Unit) {
    val auth: AuthViewModel = viewModel(factory = viewModelFactory { initializer { AuthViewModel(container.auth, createSavedStateHandle()) } })
    val profile: ProfileViewModel = viewModel(factory = viewModelFactory { initializer { ProfileViewModel(container.profile, container.session, container.settings, container.localData) } })
    val session by container.session.state.collectAsStateWithLifecycle()
    val authState by auth.state.collectAsStateWithLifecycle()
    val theme by container.settings.theme.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var resetMode by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { container.session.restore() }
    LaunchedEffect(reset) {
        if (reset != null) { resetMode = true; auth.openReset(reset.token); onResetHandled() }
    }
    var resetAccountId by rememberSaveable { mutableStateOf(session.user?.id) }
    LaunchedEffect(reset, session.user?.id, authState.destination) {
        if (reset != null) resetAccountId = session.user?.id
        else if (resetMode && (authState.destination == AuthRoutes.Login || resetAccountId != session.user?.id)) {
            resetMode = false
        }
    }
    var maintenance by remember(container.health) { mutableStateOf(false) }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner, container.health) {
        owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                var checkAfter = 60L
                try {
                    container.health.ready()
                    maintenance = false
                } catch (error: CancellationException) {
                    throw error
                } catch (error: AppException) {
                    if (error.status == 503) {
                        maintenance = true
                        checkAfter = (error.retryAfterSeconds ?: 15).coerceIn(5, 300)
                    }
                } catch (_: java.io.IOException) { }
                delay(checkAfter * 1000)
            }
        }
    }
    StudyChineseTheme(darkTheme = when (theme) { AppTheme.System -> isSystemInDarkTheme(); AppTheme.Light -> false; AppTheme.Dark -> true }) {
        Column(Modifier.fillMaxSize()) {
            if (maintenance) Surface(color = StudyColor.WarningTint.resolve()) {
                StudyText("Máy chủ đang khởi động hoặc bảo trì. Ứng dụng sẽ tự kiểm tra lại.",
                    Modifier.fillMaxWidth().safeDrawingPadding().padding(horizontal = 16.dp, vertical = 8.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }, color = StudyColor.Warning)
            }
            if (!resetMode && (session.loading || session.error != null)) {
                StudyScreen {
                    StudyHeader("Study Chinese", "Kiểm tra phiên đăng nhập", "")
                    if (session.loading) CircularProgressIndicator()
                    else {
                        OperationStatus(session.error?.let(::errorMessage), null)
                        StudyButton("Thử lại", { scope.launch { container.session.restore() } })
                        StudyButton("Đăng nhập lại", { container.session.clear() })
                    }
                }
            } else StudyChineseApp(if (resetMode) AuthRoutes.NewPassword else if (session.user != null)
                tabRoute(HomeRoutes.Home, studyCourseForLanguage(session.user?.preferredLanguage)) else AuthRoutes.Welcome, container, auth, profile, pushAlert, onPushHandled, pushConfigured, hasPushPermission)
        }
    }
}
