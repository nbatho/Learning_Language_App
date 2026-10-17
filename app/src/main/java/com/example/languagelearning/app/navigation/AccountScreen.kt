package com.example.languagelearning.app.navigation

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.core.security.GoogleAccount
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.feature.auth.AuthViewModel
import com.example.languagelearning.feature.auth.screens.*
import com.example.languagelearning.feature.profile.ProfileViewModel
import com.example.languagelearning.feature.profile.PersonalProgressViewModel
import com.example.languagelearning.feature.progress.screens.PersonalProgressScreen
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.v2.V2TopBar
import androidx.compose.ui.res.stringResource
import com.example.languagelearning.R
import com.example.languagelearning.feature.profile.screens.*

@Composable
internal fun AccountScreen(route: String, actions: ScreenActions, container: AppContainer, auth: AuthViewModel, profile: ProfileViewModel,
    progress: PersonalProgressViewModel? = null) {
    val a by auth.state.collectAsStateWithLifecycle()
    val p by profile.state.collectAsStateWithLifecycle()
    val stats = progress?.state?.collectAsStateWithLifecycle()?.value
    val session by container.session.state.collectAsStateWithLifecycle()
    val appliedTheme by container.settings.theme.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var permission by remember { mutableStateOf(container.reminders.hasPermission()) }
    val permissionPrefs = remember { context.getSharedPreferences("notification_permission", 0) }
    fun openSettings() { context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permission = container.reminders.hasPermission()
        profile.permissionsChanged()
        if (!granted) actions.navigate("PROFILE-04")
    }
    fun requestPermission() {
        if (Build.VERSION.SDK_INT >= 33 && !permission) {
            val asked = permissionPrefs.getBoolean("asked", false)
            if (!asked || (context as? Activity)?.let { ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.POST_NOTIFICATIONS) } == true) {
                permissionPrefs.edit().putBoolean("asked", true).apply()
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else actions.navigate("PROFILE-04")
        } else openSettings()
    }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) { permission = container.reminders.hasPermission(); profile.permissionsChanged() }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val google = { auth.google { GoogleAccount.idToken(context) } }
    val user = session.user
    when (route) {
        "AUTH-03" -> RegisterScreen(actions, a, auth::name, auth::email, auth::password, auth::register, google, auth::resend)
        "AUTH-04", "AUTH-07" -> VerifyEmailScreen(actions,
            if (route == "AUTH-07") EmailVerificationState.InvalidCode else EmailVerificationState.AwaitingCode,
            a, auth::email, auth::code, auth::verify, auth::resend)
        "AUTH-05" -> LoginScreen(actions, a, auth::email, auth::password, auth::login, google)
        "AUTH-06" -> ResetPasswordScreen(actions, a, auth::email, auth::requestReset)
        "AUTH-09" -> NewPasswordScreen(actions, a, auth::password, auth::confirm, auth::reset)
        "PROFILE-01" -> if (user != null) ProfileHomeScreen(actions, user, p.copy(theme = appliedTheme), stats?.week,
            { profile.load(); progress?.load(current = true) })
        "PROFILE-02" -> if (user != null) EditProfileScreen(actions, user, p, profile::name, profile::saveName,
            { profile.linkGoogle { GoogleAccount.idToken(context) } })
        "PROFILE-03" -> NotificationsScreen(actions, p, permission, profile::reminder, profile::saveReminder, ::requestPermission)
        "PROFILE-04" -> NotificationPermissionScreen(actions, ::openSettings)
        "PROFILE-05" -> DeviceDataScreen(actions, p.data)
        "PROFILE-06" -> AppearanceScreen(actions, p, profile::theme, profile::applyTheme)
        "PROFILE-07" -> SignOutScreen(actions, p) { profile.logout { GoogleAccount.clear(context) } }
        "PROFILE-08", "PROFILE-09" -> ClearLocalDataScreen(actions,
            if (route == "PROFILE-09") ClearLocalDataState.Complete else ClearLocalDataState.Confirmation,
            p, profile::clearData)
        "PROFILE-10" -> if (user != null) LearningPreferencesScreen(p, actions, profile::preferences, profile::savePreferences, profile::load)
        "PROGRESS-01", "PROGRESS-02" -> if (stats != null) {
            val monthly = route == "PROGRESS-02"
            PersonalProgressScreen(stats, monthly, actions, { progress.load(monthly) }, { progress.move(monthly, it) })
        }
        "PLAN-01", "PLAN-02", "PLAN-03", "PLAN-04", "PLAN-05", "PLAN-06", "PLAN-07", "PLAN-08", "PLAN-09" -> StudyScreen {
            V2TopBar(stringResource(R.string.tab_profile), stringResource(R.string.personal_plan_unavailable), actions.back)
            StudyText(stringResource(R.string.personal_plan_explanation))
            StudyButton(stringResource(R.string.personal_learn), { actions.navigate("COURSE-04") })
            StudyButton(stringResource(R.string.v2_profile_reminder), { actions.navigate("PROFILE-03") })
        }
        else -> studyScreens.first { it.route == route }.content(actions)
    }
}
