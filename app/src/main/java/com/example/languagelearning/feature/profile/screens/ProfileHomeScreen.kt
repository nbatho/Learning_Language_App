package com.example.languagelearning.feature.profile.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.preferences.AppTheme
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes
import com.example.languagelearning.feature.profile.ProfileUiState
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes
import com.example.languagelearning.feature.progress.StatsState
import com.example.languagelearning.feature.progress.navigation.ProgressRoutes

/** Hiển thị hồ sơ, thống kê và các công cụ học tập cá nhân. */
@Composable
fun ProfileHomeScreen(actions: ScreenActions = ScreenActions.Preview,
    user: User = User("preview", "Minh An", "an@example.com"), state: ProfileUiState = ProfileUiState(),
    stats: StatsState? = null, onRefresh: () -> Unit = {}) {
    val loadingLabel = stringResource(R.string.personal_loading)
    StudyScreen(gap = 12) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            StudyText(stringResource(R.string.v2_profile_context), size = 13, lineHeight = 18, weight = FontWeight.Bold, color = StudyColor.Muted)
            StudyText(stringResource(R.string.v2_profile_title), size = 28, lineHeight = 36, weight = FontWeight.ExtraBold)
        }
        StudyPanel(color = StudyColor.Highlight, radius = 16, horizontalPadding = 14, verticalPadding = 14,
            onClick = { actions.navigate(ProfileRoutes.EditProfile) }) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(52.dp).background(StudyColor.Primary.resolve(), RoundedCornerShape(999.dp)), contentAlignment = Alignment.Center) {
                    StudyText(user.displayName.split(" ").filter { it.isNotBlank() }.takeLast(2).map { it.first().uppercaseChar() }.joinToString(""),
                        size = 18, lineHeight = 24, weight = FontWeight.ExtraBold, color = StudyColor.OnPrimary)
                }
                Column(Modifier.weight(1f)) {
                    StudyText(user.displayName, size = 20, lineHeight = 28, weight = FontWeight.ExtraBold)
                    StudyText(user.email.orEmpty(), size = 13, lineHeight = 18, color = StudyColor.Muted,
                        maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
                Box(Modifier.size(44.dp).background(StudyColor.Surface.resolve(), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    V2Asset("267f1.svg", Modifier.size(20.dp))
                }
            }
        }
        OperationStatus(state.error, state.message)
        OperationStatus(stats?.error, null)
        if (state.error != null || stats?.error != null) StudyButton(stringResource(R.string.personal_refresh), onRefresh, enabled = !state.busy && stats?.loading != true)
        // The tiles keep their place while the week loads; "…" marks a value on its way, "—" one that is missing.
        val pending = if (stats?.loading == true) "…" else "—"
        Row(Modifier.fillMaxWidth().semantics { if (stats?.loading == true && stats.data == null) stateDescription = loadingLabel },
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            V2StatTile(stats?.data?.let { stringResource(R.string.personal_count_lessons, it.completedLessons) } ?: pending,
                stringResource(R.string.personal_week_lessons), "0ae44.svg", Modifier.weight(1f))
            V2StatTile(stats?.data?.let { stringResource(R.string.personal_count_words, it.reviewedLexemes) } ?: pending,
                stringResource(R.string.personal_week_words), "24db7.svg", Modifier.weight(1f))
        }
        StudyText(stringResource(R.string.v2_profile_learning), size = 12, lineHeight = 17, weight = FontWeight.ExtraBold, color = StudyColor.Muted)
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, horizontalPadding = 12, verticalPadding = 0, gap = 0) {
            V2ActionRow(stringResource(R.string.v2_profile_progress), stringResource(R.string.v2_profile_progress_detail), "9e6df.svg", { actions.navigate(ProgressRoutes.Weekly) }, plain = true)
            HorizontalDivider(color = StudyColor.Border.resolve())
            V2ActionRow(stringResource(R.string.v2_profile_plan), stringResource(R.string.personal_plan_detail), "d6388.svg", { actions.navigate(PlannerRoutes.CurrentPlan) }, plain = true, tone = StudyColor.WarningTint)
        }
        StudyText(stringResource(R.string.v2_profile_settings), size = 12, lineHeight = 17, weight = FontWeight.ExtraBold, color = StudyColor.Muted)
        val theme = when (state.theme) { AppTheme.System -> stringResource(R.string.v2_profile_theme_system); AppTheme.Light -> stringResource(R.string.v2_profile_theme_light); AppTheme.Dark -> stringResource(R.string.v2_profile_theme_dark) }
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, horizontalPadding = 12, verticalPadding = 0, gap = 0) {
            V2ActionRow(stringResource(R.string.personal_preferences),
                stringResource(R.string.personal_preferences_language_detail,
                    stringResource(if (user.preferredLanguage == "en") R.string.personal_en else R.string.personal_zh)),
                "267f1.svg", { actions.navigate(ProfileRoutes.LearningPreferences) }, plain = true, tone = StudyColor.Track)
            HorizontalDivider(color = StudyColor.Border.resolve())
            V2ActionRow(stringResource(R.string.v2_profile_theme), theme, "643c5.svg", { actions.navigate(ProfileRoutes.Appearance) }, plain = true, tone = StudyColor.Track)
            HorizontalDivider(color = StudyColor.Border.resolve())
            V2ActionRow(stringResource(R.string.v2_profile_reminder), "Nhắc theo lịch học và giờ yên lặng",
                "56c61.svg", { actions.navigate(ProfileRoutes.Notifications) }, plain = true, tone = StudyColor.Track)
            HorizontalDivider(color = StudyColor.Border.resolve())
            V2ActionRow(stringResource(R.string.v2_profile_data), stringResource(R.string.v2_profile_data_detail), "1ad5f.svg", { actions.navigate(ProfileRoutes.DeviceData) }, plain = true, tone = StudyColor.Track)
            // Always shown: Google-only accounts still need "sign out of every device"; the screen hides the password form for them.
            HorizontalDivider(color = StudyColor.Border.resolve())
            V2ActionRow(stringResource(R.string.personal_security), stringResource(R.string.personal_security_detail),
                "d3de4.svg", { actions.navigate(ProfileRoutes.Security) }, plain = true, tone = StudyColor.Track)
        }
        V2ActionRow(stringResource(R.string.v2_profile_logout), "", "0966c.svg", { actions.navigate(ProfileRoutes.SignOut) }, tone = StudyColor.DangerTint, danger = true)
    }

}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProfileHomeScreenPreview() {
    StudyChineseTheme { ProfileHomeScreen() }
}
