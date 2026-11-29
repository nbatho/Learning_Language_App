package com.example.languagelearning.feature.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.DailyStudy
import com.example.languagelearning.feature.progress.components.WeeklyChart
import com.example.languagelearning.feature.progress.navigation.ProgressRoutes
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PersonalProgressScreen(state: PersonalProgressState, selectedPeriod: ProgressPeriod, actions: ScreenActions,
    onRetry: () -> Unit, onMove: (Long) -> Unit) {
    val monthly = selectedPeriod.monthly
    val period = if (monthly) state.month else state.week
    val next = if (monthly) period.from.plusMonths(1) else period.from.plusWeeks(1)
    val date = DateTimeFormatter.ofPattern("dd/MM")
    val title = if (monthly) R.string.v2_progress_02_002 else R.string.personal_week_title
    val caption = if (monthly) "Tháng ${period.from.format(DateTimeFormatter.ofPattern("MM/yyyy"))}"
        else "${period.from.format(date)}–${next.minusDays(1).format(date)} · Phút học"
    StudyScreen(gap = 14) {
        Box {
            StudyHeader(stringResource(R.string.v2_profile_progress), stringResource(title),
                "${stringResource(R.string.personal_stats_context)} · $caption", boldSubtitle = true)
            Box(Modifier.align(Alignment.TopEnd)) { V2BackButton(actions.back) }
        }
        PeriodTabs(monthly, actions)
        if (period.loading && period.data == null) StudySkeleton(lines = 3, description = stringResource(R.string.personal_loading))
        if (period.error != null) RequestStatus(false, period.error, stringResource(R.string.personal_refresh), onRetry)
        period.data?.let { stats ->
            val detail = stats.breakdown
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                V2StatTile(stringResource(R.string.personal_minutes, stats.activeSeconds / 60),
                    if (monthly) "Tháng ${period.from.format(DateTimeFormatter.ofPattern("MM"))}" else "Cả tuần",
                    "76bb3.svg", Modifier.weight(1f))
                if (monthly) V2StatTile(stringResource(R.string.personal_count_words, stats.reviewedLexemes),
                    "Từ duy nhất", "b8130.svg", Modifier.weight(1f))
                else V2StatTile(detail?.let { "${longestStudyRun(it.days)} ngày" } ?: "—",
                    "Chuỗi học", "0ae44.svg", Modifier.weight(1f))
            }
            StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, gap = 12) {
                StudyText(if (monthly) "Phút học theo tuần" else "Phút học mỗi ngày · trục bắt đầu từ 0",
                    size = 14, lineHeight = 20, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                if (detail == null) StudyText("Chưa có dữ liệu chi tiết cho biểu đồ.", size = 13, color = StudyColor.Muted)
                else {
                    val bins = if (monthly) detail.days.chunked(7).mapIndexed { index, days ->
                        "Tuần ${index + 1}" to days.sumOf { it.activeSeconds } / 60
                    } else detail.days.mapIndexed { index, day -> (if (index == 6) "CN" else "T${index + 2}") to day.activeSeconds / 60 }
                    WeeklyChart(bins.map { it.first }, bins.map { it.second })
                }
            }
            StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, gap = 0) {
                StudyText(if (monthly) "Tổng quan tháng" else "Tổng quan tuần", size = 13, lineHeight = 18,
                    weight = FontWeight.Bold, color = StudyColor.Muted, modifier = Modifier.padding(bottom = 6.dp))
                if (!monthly) ProgressLine("Từ duy nhất đã ôn", stats.reviewedLexemes.toString())
                ProgressLine("Bài hoàn thành", stats.completedLessons.toString())
                if (monthly) {
                    val scores = detail?.averageAssessmentScore?.let { score ->
                        "${detail.gradedAssessments} · ${String.format(Locale.getDefault(), "%.1f", score)}/100"
                    }
                    ProgressLine("Kỳ kiểm tra", scores ?: stringResource(R.string.personal_no_accuracy))
                } else ProgressLine(stringResource(R.string.personal_accuracy),
                    stats.accuracy?.let { String.format(Locale.getDefault(), "%.1f%%", it) }
                        ?: stringResource(R.string.personal_no_accuracy))
            }
            if (monthly) StudyPanel(color = StudyColor.BlueTint, border = StudyColor.Blue) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                        V2Asset("20772.svg", Modifier.size(24.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        StudyText("Cách tính điểm kỹ năng", weight = FontWeight.ExtraBold)
                        StudyText("Chỉ tính các bài kiểm tra đã chấm. Kết quả trò chơi và tự luyện được ghi riêng.",
                            size = 13, lineHeight = 18, color = StudyColor.Muted)
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.personal_previous), { onMove(-1) }, Modifier.weight(1f),
                background = StudyColor.Surface, enabled = !period.loading)
            StudyButton(stringResource(R.string.personal_next), { onMove(1) }, Modifier.weight(1f), background = StudyColor.Surface,
                enabled = !period.loading && next <= LocalDate.now(ZoneId.of(state.timezone)))
        }
    }
}

@Composable
private fun PeriodTabs(monthly: Boolean, actions: ScreenActions) {
    val shape = RoundedCornerShape(12.dp)
    Row(Modifier.fillMaxWidth().background(StudyColor.Track.resolve(), shape).padding(4.dp).selectableGroup()) {
        listOf(ProgressRoutes.Weekly to R.string.personal_week, ProgressRoutes.Monthly to R.string.personal_month)
            .forEachIndexed { index, (route, label) ->
                val selected = monthly == (index == 1)
                Box(Modifier.weight(1f).clip(shape).background(
                    if (selected) StudyColor.Surface.resolve() else StudyColor.Track.resolve()
                ).selectable(selected, role = Role.Tab) { actions.replace(route) }.heightIn(min = 36.dp),
                    contentAlignment = Alignment.Center) {
                    StudyText(stringResource(label), size = 14, lineHeight = 20, weight = FontWeight.Bold,
                        color = if (selected) StudyColor.Heading else StudyColor.Muted)
                }
            }
    }
}

@Composable
private fun ProgressLine(label: String, value: String) {
    HorizontalDivider(color = StudyColor.Border.resolve())
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StudyText(label, Modifier.weight(1f), size = 14, lineHeight = 20, color = StudyColor.Text)
        StudyText(value, size = 14, lineHeight = 20, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
    }
}

private fun longestStudyRun(days: List<DailyStudy>): Int {
    var streak = 0
    var longest = 0
    for (day in days) {
        streak = if (day.activeSeconds > 0) streak + 1 else 0
        longest = maxOf(longest, streak)
    }
    return longest
}
