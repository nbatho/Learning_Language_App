package com.example.languagelearning.feature.profile

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.core.preferences.AppSettings
import com.example.languagelearning.core.security.GoogleAccount
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.domain.repository.AccountSecurityStore
import com.example.languagelearning.domain.repository.ProfileRepository
import com.example.languagelearning.domain.repository.NotificationRepository
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes
import com.example.languagelearning.feature.profile.screens.*
import com.example.languagelearning.feature.progress.PersonalProgressViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Composable
internal fun ProfileRoute(route: String, actions: ScreenActions, viewModel: ProfileViewModel,
    user: User?, settings: AppSettings, progress: PersonalProgressViewModel, repository: ProfileRepository,
    notifications: NotificationRepository, pushConfigured: Boolean, hasPushPermission: () -> Boolean) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val stats by progress.state.collectAsStateWithLifecycle()
    val appliedTheme by settings.theme.collectAsStateWithLifecycle()
    var clearComplete by rememberSaveable(route, user?.id) { mutableStateOf(false) }
    LaunchedEffect(viewModel, user?.id, route) {
        viewModel.initialize(user?.id)
        if (route in setOf(ProfileRoutes.ProfileHome, ProfileRoutes.EditProfile, ProfileRoutes.LearningPreferences)) viewModel.load()
        viewModel.refreshData()
    }
    LaunchedEffect(viewModel, user?.id, route) {
        if (route == ProfileRoutes.ClearLocalDataConfirmation) {
            viewModel.initialize(user?.id)
            viewModel.beginClearData()
            viewModel.state.map { it.localDataCleared }.distinctUntilChanged().collect { cleared ->
                if (cleared) clearComplete = true
            }
        }
    }
    LaunchedEffect(progress, user?.id, user?.timezone, route) {
        progress.initialize(user?.id, user?.timezone ?: "Asia/Ho_Chi_Minh")
        if (route == ProfileRoutes.ProfileHome) progress.load(current = true)
    }
    when (route) {
        ProfileRoutes.ProfileHome -> if (user != null) ProfileHomeScreen(actions, user, state.copy(theme = appliedTheme),
            stats.week, { viewModel.load(); progress.load(current = true) })
        ProfileRoutes.Security -> if (user != null) {
            val context = LocalContext.current
            SecurityRoute(actions, user.id, repository, settings, AccountActionsUiState(state.busy, state.error),
                onLogoutAll = { viewModel.logoutAll { GoogleAccount.clear(context) } },
                onDeleteWithPassword = { password -> viewModel.deleteAccount(password, { null }) { GoogleAccount.clear(context) } },
                onDeleteWithGoogle = { viewModel.deleteAccount(null, { GoogleAccount.idToken(context) }) { GoogleAccount.clear(context) } })
        }
        ProfileRoutes.EditProfile -> if (user != null) {
            val context = LocalContext.current
            EditProfileScreen(actions, user, state, viewModel::name, viewModel::saveName,
                { viewModel.linkGoogle { GoogleAccount.idToken(context) } })
        }
        ProfileRoutes.Notifications, ProfileRoutes.NotificationPermission -> if (user != null)
            NotificationSettingsRoute(route, actions, user.id, notifications, pushConfigured, hasPushPermission)
        ProfileRoutes.DeviceData -> DeviceDataScreen(actions, state.data)
        ProfileRoutes.Appearance -> AppearanceScreen(actions, state, viewModel::theme, viewModel::applyTheme)
        ProfileRoutes.SignOut -> {
            val context = LocalContext.current
            SignOutScreen(actions, state) { viewModel.logout { GoogleAccount.clear(context) } }
        }
        ProfileRoutes.ClearLocalDataConfirmation, ProfileRoutes.ClearLocalDataComplete -> ClearLocalDataScreen(actions,
            if (route == ProfileRoutes.ClearLocalDataComplete || clearComplete) ClearLocalDataState.Complete else ClearLocalDataState.Confirmation,
            state, viewModel::clearData)
        ProfileRoutes.LearningPreferences -> if (user != null) LearningPreferencesScreen(state, actions,
            viewModel::preferences, viewModel::savePreferences, viewModel::load,
            savedLanguage = com.example.languagelearning.domain.model.learningLanguageCode(user.preferredLanguage))
    }
}

/** The ViewModel is scoped to this back-stack entry, so typed passwords are dropped when the screen closes. */
@Composable
private fun SecurityRoute(actions: ScreenActions, userId: String, repository: ProfileRepository, security: AccountSecurityStore,
    account: AccountActionsUiState, onLogoutAll: () -> Unit, onDeleteWithPassword: (String) -> Unit, onDeleteWithGoogle: () -> Unit) {
    val model: ChangePasswordViewModel = viewModel(factory = viewModelFactory {
        initializer { ChangePasswordViewModel(repository, security) }
    })
    val state by model.state.collectAsStateWithLifecycle()
    LaunchedEffect(model, userId) { model.initialize(userId) }
    SecurityScreen(state, actions, model::current, model::new, model::confirmation, model::submit, account, onLogoutAll,
        onDeleteWithPassword, onDeleteWithGoogle)
}

/** Permission observation is only active while a notification screen needs it. */
@Composable
private fun NotificationSettingsRoute(route: String, actions: ScreenActions,
    userId: String, repository: NotificationRepository, configured: Boolean, hasPermission: () -> Boolean) {
    val viewModel: NotificationViewModel = viewModel(key = "notifications:$userId", factory = viewModelFactory {
        initializer { NotificationViewModel(repository) }
    })
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var permission by remember { mutableStateOf(hasPermission()) }
    val permissionPrefs = remember(context) { context.getSharedPreferences("notification_permission", 0) }
    fun openSettings() {
        context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permission = hasPermission()
        if (!granted) actions.navigate(ProfileRoutes.NotificationPermission)
    }
    DisposableEffect(owner, hasPermission) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permission = hasPermission()
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    if (route == ProfileRoutes.NotificationPermission) NotificationPermissionScreen(actions, ::openSettings)
    else LiveNotificationsScreen(actions, state, viewModel, configured, permission) {
        if (Build.VERSION.SDK_INT >= 33 && !permission) {
            val asked = permissionPrefs.getBoolean("asked", false)
            if (!asked || (context as? Activity)?.let {
                    ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.POST_NOTIFICATIONS)
                } == true) {
                permissionPrefs.edit().putBoolean("asked", true).apply()
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else actions.navigate(ProfileRoutes.NotificationPermission)
        } else openSettings()
    }
}
