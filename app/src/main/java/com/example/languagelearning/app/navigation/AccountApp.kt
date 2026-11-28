package com.example.languagelearning.app.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.res.stringResource
import com.example.languagelearning.R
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
    var confirmSignIn by rememberSaveable { mutableStateOf(false) }
    var lastRoute by rememberSaveable { mutableStateOf<String?>(null) }
    var routeOwner by rememberSaveable { mutableStateOf<String?>(null) }
    var interruptedAccount by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(session.expiredUserId, session.user?.id) {
        if (session.expiredUserId != null) interruptedAccount = session.expiredUserId
        else if (session.user == null) {
            interruptedAccount = null
            routeOwner = null
            lastRoute = null
        }
    }
    LaunchedEffect(Unit) { container.session.restore() }
    LaunchedEffect(reset) {
        if (reset != null) { resetMode = true; auth.openReset(reset.token); onResetHandled() }
    }
    var resetAccountId by rememberSaveable { mutableStateOf(session.user?.id) }
    LaunchedEffect(reset, session.user?.id, authState.destination) {
        if (reset != null) resetAccountId = session.user?.id
        else if (resetMode) {
            if (authState.destination == AuthRoutes.Login || (resetAccountId != null && resetAccountId != session.user?.id)) {
                resetMode = false
            } else {
                resetAccountId = session.user?.id
            }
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
                StudyText(stringResource(R.string.ui_may_chu_dang_khoi_dong_hoac_bao_tri_ung_dung_se_tu_kiem),
                    Modifier.fillMaxWidth().safeDrawingPadding().padding(horizontal = 16.dp, vertical = 8.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite }, color = StudyColor.Warning)
            }
            val uncertain = (session.error as? AppException)?.code == "REFRESH_UNCERTAIN"
            val retry = { scope.launch { container.session.restore() }; Unit }
            val requestSignIn = { confirmSignIn = true }
            if (!resetMode && session.user == null && (session.loading || session.error != null)) {
                StudyScreen {
                    StudyHeader(stringResource(R.string.app_name), stringResource(R.string.session_loading), "")
                    if (session.loading) StudyLoadingIndicator()
                    else {
                        OperationStatus(if (uncertain) stringResource(R.string.session_sign_in_required) else session.error?.let(::errorMessage), null)
                        if (!uncertain) StudyButton(stringResource(R.string.remote_retry), retry)
                        StudyButton(stringResource(R.string.session_sign_in_again), requestSignIn)
                    }
                }
            } else {
                if (!resetMode && session.user != null && session.error != null) {
                    Surface(color = StudyColor.WarningTint.resolve()) {
                        Column(Modifier.fillMaxWidth().safeDrawingPadding().padding(horizontal = 16.dp)) {
                            StudyText(stringResource(if (uncertain) R.string.session_sign_in_required else R.string.session_offline),
                                Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                            TextButton(if (uncertain) requestSignIn else retry) {
                                Text(stringResource(if (uncertain) R.string.session_sign_in_again else R.string.remote_retry))
                            }
                        }
                    }
                }
                val user = session.user
                val resume = lastRoute.takeIf { user != null && user.id == routeOwner && user.id == interruptedAccount }
                val start = when {
                    user != null -> tabRoute(HomeRoutes.Home, studyCourseForLanguage(user.preferredLanguage))
                    session.expiredUserId != null -> AuthRoutes.Login
                    else -> AuthRoutes.Welcome
                }
                StudyChineseApp(start, container, auth, profile, pushAlert, onPushHandled, pushConfigured, hasPushPermission,
                    resumeRoute = resume, onResumeHandled = { interruptedAccount = null },
                    passwordResetActive = resetMode, onPasswordResetDismissed = { resetMode = false; auth.clearSecrets() },
                    onLearningRoute = { route ->
                        if (user != null && resume == null) { routeOwner = user.id; lastRoute = route }
                    })
            }
            if (confirmSignIn) AlertDialog(
                onDismissRequest = { confirmSignIn = false },
                title = { Text(stringResource(R.string.session_sign_in_again)) },
                text = { Text(stringResource(R.string.session_sign_in_confirm)) },
                confirmButton = { TextButton({ confirmSignIn = false; container.session.requireSignIn() }) {
                    Text(stringResource(R.string.session_sign_in_again))
                } },
                dismissButton = { TextButton({ confirmSignIn = false }) { Text(stringResource(android.R.string.cancel)) } },
            )
        }
    }
}
