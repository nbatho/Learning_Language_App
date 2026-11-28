package com.example.languagelearning.feature.home

import androidx.compose.runtime.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.course.StudyAccess
import com.example.languagelearning.feature.course.lessonsRoute
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.lesson.navigation.lessonOverviewRoute
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes
import com.example.languagelearning.feature.progress.navigation.ProgressRoutes
import com.example.languagelearning.feature.review.navigation.ReviewRoutes
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
internal fun HomeRoute(courseId: String?, user: User?, viewModel: CourseViewModel,
    home: HomeDashboardViewModel, reviewEnabled: Boolean, plannerEnabled: Boolean,
    actions: ScreenActions, onChooseCourse: (Course) -> Unit, onChooseLesson: (Lesson) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val homeState by home.state.collectAsStateWithLifecycle()
    val language = learningLanguageCode(user?.preferredLanguage)
    val selected = state.homeCourse(language, courseId)
    val owner = LocalLifecycleOwner.current
    val key = user?.let { HomeDashboardKey(it.id, selected?.id, reviewEnabled, plannerEnabled) }
    // Only a dashboard loaded for this account, course and flag set is shown.
    val dashboard = homeState.dashboard?.takeIf { homeState.key == key }
    // Each return to the tab refreshes silently; the last dashboard stays on screen meanwhile.
    LaunchedEffect(owner, user, selected?.id, state.loaded, reviewEnabled, plannerEnabled) {
        if (user != null && state.loaded) owner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            home.load(selected, user, reviewEnabled, plannerEnabled)
        }
    }
    LaunchedEffect(viewModel, user?.id) { if (user != null) viewModel.load() }
    StudyAccess(user != null, actions) {
        StudyScreen(gap = 16, topPadding = 16) {
            val name = user?.displayName.orEmpty()
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).background(StudyColor.Highlight.resolve(), CircleShape), contentAlignment = Alignment.Center) {
                    StudyText(name.trim().take(1).uppercase(), size = 20, color = StudyColor.Heading)
                }
                Column(Modifier.weight(1f)) {
                    StudyText(stringResource(R.string.learning_home_greeting, name), size = 22, lineHeight = 30)
                    Row(Modifier.heightIn(min = 28.dp).clickable(role = Role.Button,
                        onClickLabel = stringResource(R.string.home_switch_course)) { actions.navigate(CourseRoutes.SwitchCourse) },
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        StudyText(selected?.title ?: stringResource(R.string.home_switch_course),
                            modifier = Modifier.weight(1f, fill = false), size = 13, lineHeight = 18,
                            weight = FontWeight.Bold, color = StudyColor.Muted)
                        V2Asset("3883e.svg", Modifier.size(14.dp))
                    }
                }
            }
            // Placeholders instead of a blocking spinner: the page keeps its shape while data arrives.
            if (state.loading && !state.loaded) {
                StudySkeleton(lines = 3, description = "Đang tải dữ liệu học tập")
                repeat(2) { StudySkeleton(lines = 1) }
            }
            RequestStatus(false, state.error, "Tải lại", { viewModel.load(true) })
            // The saved catalog is on screen but could not be refreshed (e.g. offline): report, keep it usable.
            state.refreshError?.let { error ->
                OperationStatus("Đang hiện dữ liệu đã lưu. $error", null)
                StudyButton(stringResource(R.string.personal_refresh), { viewModel.load(true) }, enabled = !state.loading)
            }
            // Until the first answer for this course, every section shows its placeholder.
            val sections = dashboard ?: HomeDashboard.Pending.takeIf {
                user != null && state.loaded && state.error == null && (homeState.refreshing || homeState.key != key)
            }
            if (state.loaded && state.error == null && sections == null && user != null)
                StudyButton(stringResource(R.string.ui_tai_lai_du_lieu), { home.load(selected, user, reviewEnabled, plannerEnabled) })
            if (state.loaded && state.error == null) {
                if (selected == null) {
                    StudyText(stringResource(R.string.ui_ban_chua_ghi_danh_khoa_hoc_trong_ngon_ngu_nay))
                    StudyButton(stringResource(R.string.ui_tim_khoa_hoc), { actions.navigate(CourseRoutes.ChooseCourse) })
                } else {
                    val next = sections?.nextLesson
                    if (next?.pending == true) StudySkeleton(lines = 3)
                    else StudyPanel(color = StudyColor.Primary, gap = 10, verticalPadding = 18, horizontalPadding = 18) {
                        val item = next?.value
                        if (item != null) StudyText(stringResource(R.string.v2_home_01_005), size = 12,
                            lineHeight = 17, weight = FontWeight.ExtraBold, color = StudyColor.OnPrimary)
                        StudyText(item?.title ?: selected.title, size = 24, lineHeight = 32, color = StudyColor.OnPrimary)
                        val task = sections?.schedule?.value?.tasks?.firstOrNull { item != null && it.lessonId == item.id }
                        if (task != null) StudyText(stringResource(R.string.learning_minutes, task.estimatedMinutes),
                            size = 14, lineHeight = 20, color = StudyColor.OnPrimary)
                        val label = stringResource(if (item == null) R.string.home_01_008 else R.string.v2_home_01_008)
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                            .background(StudyColor.Surface.resolve()).clickable(role = Role.Button) {
                                onChooseCourse(selected)
                                if (item == null) actions.navigate("${lessonsRoute(selected)}?courseId=${selected.id}")
                                else {
                                    onChooseLesson(item)
                                    actions.navigate(lessonOverviewRoute(item, selected.languageCode == "en"))
                                }
                            }, horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically) {
                            V2Asset("078c8.svg", Modifier.size(20.dp))
                            StudyText(label, size = 15, lineHeight = 20, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                        }
                    }
                    OperationStatus(next?.error ?: sections?.progress?.error, null)
                }
            }
            sections?.let { data ->
                if (data.today?.pending == true) StudySkeleton(lines = 2)
                data.today?.value?.let { stats ->
                    StudyText(stringResource(R.string.learning_home_today), size = 17, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        V2StatTile(stringResource(R.string.learning_minutes, stats.activeSeconds / 60),
                            stringResource(R.string.v2_home_01_013), "b2137.svg", Modifier.weight(1f))
                        V2StatTile(stats.completedLessons.toString(), stringResource(R.string.learning_home_completed),
                            "0cb74.svg", Modifier.weight(1f))
                    }
                }
                OperationStatus(data.today?.error, null)
                if (reviewEnabled || (plannerEnabled && selected != null))
                    StudyText(stringResource(R.string.v2_home_01_015), size = 17, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                if (reviewEnabled) {
                    data.review.value?.let { schedule ->
                        V2ActionRow(stringResource(R.string.learning_home_review, schedule.dueCount), "", "24db7.svg", {
                            actions.navigate(if (language == "en") ReviewRoutes.AcademicReview else ReviewRoutes.ReviewHome)
                        })
                    }
                    if (data.review.pending) StudySkeleton(lines = 1, description = "Đang tải thẻ ôn tập")
                    OperationStatus(data.review.error, null)
                }
                if (plannerEnabled && selected != null) {
                    data.schedule.value?.let { schedule ->
                        if (schedule.tasks.isEmpty()) V2ActionRow(stringResource(R.string.ui_lich_hoc_hom_nay),
                            stringResource(R.string.learning_home_no_tasks), "d6388.svg",
                            { actions.navigate(PlannerRoutes.CurrentPlan) }, tone = StudyColor.WarningTint)
                        else schedule.tasks.forEach { task ->
                            val time = runCatching {
                                Instant.parse(task.startsAt).atZone(ZoneId.of(schedule.timezone)).format(DateTimeFormatter.ofPattern("HH:mm"))
                            }.getOrDefault("—")
                            V2ActionRow(task.title, "$time · ${task.estimatedMinutes} phút", "d6388.svg", {
                                actions.navigate(PlannerRoutes.task(selected.id, task.id, task.startsAt))
                            }, tone = StudyColor.WarningTint)
                        }
                    }
                    if (data.schedule.pending) StudySkeleton(lines = 1, description = "Đang tải lịch học hôm nay")
                    OperationStatus(data.schedule.error, null)
                }
                data.week.value?.let { stats ->
                    StudyNavigationRow(stringResource(R.string.ui_tuan_nay), "${stats.activeSeconds / 60} phút học · ${stats.completedLessons} bài · ${stats.reviewedLexemes} từ đã ôn",
                        { actions.navigate(ProgressRoutes.Weekly) })
                }
                if (data.week.pending) StudySkeleton(lines = 1, description = "Đang tải thống kê tuần")
                OperationStatus(data.week.error, null)
                if (listOf(data.progress.error, data.review.error, data.schedule.error, data.week.error,
                        data.nextLesson?.error, data.today?.error).any { it != null })
                    StudyButton(stringResource(R.string.ui_tai_lai_du_lieu), { if (user != null) home.load(selected, user, reviewEnabled, plannerEnabled) }, enabled = !homeState.refreshing)
            }
        }
    }
}
