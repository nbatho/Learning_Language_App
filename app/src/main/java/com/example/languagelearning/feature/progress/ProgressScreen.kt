package com.example.languagelearning.feature.progress

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.progress.navigation.ProgressRoutes
import com.example.languagelearning.domain.model.PersonalStats
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PersonalProgressScreen(state: PersonalProgressState, selectedPeriod: ProgressPeriod, actions: ScreenActions,
    onRetry: () -> Unit, onMove: (Long) -> Unit) {
    val monthly = selectedPeriod == ProgressPeriod.Month
    val period = if (monthly) state.month else state.week
    val next = if (monthly) period.from.plusMonths(1) else period.from.plusWeeks(1)
    val format = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    val chipColors = FilterChipDefaults.filterChipColors(selectedContainerColor = StudyColor.Highlight.resolve(),
        selectedLabelColor = StudyColor.Heading.resolve(), containerColor = StudyColor.Surface.resolve())
    StudyScreen {
        V2TopBar(stringResource(R.string.tab_profile), stringResource(if (monthly) R.string.personal_month_title else R.string.personal_week_title), actions.back)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(!monthly, { actions.replace(ProgressRoutes.Weekly) }, colors = chipColors, label = { StudyText(stringResource(R.string.personal_week)) })
            FilterChip(monthly, { actions.replace(ProgressRoutes.Monthly) }, colors = chipColors, label = { StudyText(stringResource(R.string.personal_month)) })
        }
        StudyText(stringResource(R.string.personal_stats_context), weight = FontWeight.Bold)
        StudyText(stringResource(R.string.personal_range, period.from.format(format), next.minusDays(1).format(format), state.timezone), size = 13, color = StudyColor.Muted)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.personal_previous), { onMove(-1) }, Modifier.weight(1f), background = StudyColor.Surface)
            StudyButton(stringResource(R.string.personal_next), { onMove(1) }, Modifier.weight(1f), background = StudyColor.Surface,
                enabled = next <= LocalDate.now(ZoneId.of(state.timezone)))
        }
        if (period.loading) { CircularProgressIndicator(); StudyText(stringResource(R.string.personal_loading)) }
        OperationStatus(period.error, null)
        StudyButton(stringResource(R.string.personal_refresh), onRetry, enabled = !period.loading, background = StudyColor.Surface)
        period.data?.let { stats ->
            StudyPanel(color = StudyColor.Highlight, radius = 16) {
                StatLine(stringResource(R.string.personal_completed), stringResource(R.string.personal_count_lessons, stats.completedLessons))
                StatLine(stringResource(R.string.personal_reviewed), stringResource(R.string.personal_count_words, stats.reviewedLexemes))
            }
            StudyPanel(color = StudyColor.Surface, border = StudyColor.Border) {
                StatLine(stringResource(R.string.personal_time), stringResource(R.string.personal_minutes, stats.activeSeconds / 60))
                StatLine(stringResource(R.string.personal_accuracy), stats.accuracy?.let { String.format(Locale.getDefault(), "%.1f%%", it) }
                    ?: stringResource(R.string.personal_no_accuracy))
            }
            if (stats.completedLessons == 0 && stats.reviewedLexemes == 0 && stats.activeSeconds == 0 && stats.accuracy == null)
                StudyText(stringResource(R.string.personal_empty_stats), color = StudyColor.Muted)
            StudyButton(stringResource(R.string.personal_learn), { actions.navigate(CourseRoutes.MyCourses) })
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        StudyText(label, size = 13, lineHeight = 18, color = StudyColor.Muted)
        StudyText(value, size = 22, lineHeight = 30, weight = FontWeight.ExtraBold)
    }
}

/** Preview the state-bound UI; original Figma frames remain in the catalog registry. */
@Preview(showBackground = true)
@Composable
private fun WeeklyProgressPreview() {
    ProgressPreview(ProgressPeriod.Week)
}

@Preview(showBackground = true)
@Composable
private fun MonthlyProgressPreview() {
    ProgressPreview(ProgressPeriod.Month)
}

@Composable
private fun ProgressPreview(period: ProgressPeriod) {
    val timezone = "Asia/Ho_Chi_Minh"
    val week = LocalDate.of(2026, 10, 26)
    val month = week.withDayOfMonth(1)
    val state = PersonalProgressState(
        week = StatsState(week, data = PersonalStats(week.toString(), week.plusWeeks(1).toString(), timezone, 480, 3, 12, 75.5)),
        month = StatsState(month, data = PersonalStats(month.toString(), month.plusMonths(1).toString(), timezone, 2400, 15, 48, null)),
        timezone = timezone,
    )
    StudyChineseTheme { PersonalProgressScreen(state, period, ScreenActions.Preview, {}, {}) }
}
