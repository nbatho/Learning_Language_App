package com.example.languagelearning.feature.home

import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.feature.course.CourseCompletion
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.course.StudyAccess
import com.example.languagelearning.feature.course.lessonsRoute
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes
import com.example.languagelearning.feature.progress.navigation.ProgressRoutes
import com.example.languagelearning.feature.review.navigation.ReviewRoutes
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
internal fun HomeRoute(courseId: String?, user: User?, viewModel: CourseViewModel,
    home: HomeDashboardViewModel, reviewEnabled: Boolean, plannerEnabled: Boolean,
    actions: ScreenActions, onChooseCourse: (Course) -> Unit) {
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
        StudyScreen {
            StudyText("Chào ${user?.displayName.orEmpty()}", size = 28, lineHeight = 36, weight = FontWeight.ExtraBold)
            StudyNavigationRow(stringResource(R.string.home_switch_course), "", { actions.navigate(CourseRoutes.SwitchCourse) })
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
                } else StudyPanel(color = StudyColor.Surface, border = StudyColor.Outline) {
                    StudyText(selected.title, size = 20, weight = FontWeight.ExtraBold)
                    sections?.progress?.value?.let { CourseCompletion(it) }
                    if (sections?.progress?.pending == true) StudySkeletonLines(2)
                    OperationStatus(sections?.progress?.error, null)
                    StudyButton(stringResource(R.string.home_01_008), {
                        onChooseCourse(selected)
                        actions.navigate("${lessonsRoute(selected)}?courseId=${selected.id}")
                    })
                }
            }
            sections?.let { data ->
                if (reviewEnabled) {
                    data.review.value?.let { schedule ->
                        V2ActionRow(stringResource(R.string.tab_review), "${schedule.dueCount} thẻ đến hạn", "d6388.svg", {
                            actions.navigate(if (language == "en") ReviewRoutes.AcademicReview else ReviewRoutes.ReviewHome)
                        })
                    }
                    if (data.review.pending) StudySkeleton(lines = 1, description = "Đang tải thẻ ôn tập")
                    OperationStatus(data.review.error, null)
                }
                if (plannerEnabled && selected != null) {
                    data.schedule.value?.let { schedule ->
                        if (schedule.tasks.isEmpty()) StudyNavigationRow(stringResource(R.string.ui_lich_hoc_hom_nay), "Chưa có buổi học", { actions.navigate(PlannerRoutes.CurrentPlan) })
                        else schedule.tasks.forEach { task ->
                            val time = runCatching {
                                Instant.parse(task.startsAt).atZone(ZoneId.of(schedule.timezone)).format(DateTimeFormatter.ofPattern("HH:mm"))
                            }.getOrDefault("—")
                            StudyNavigationRow(task.title, "$time · ${task.estimatedMinutes} phút", {
                                actions.navigate(PlannerRoutes.task(selected.id, task.id, task.startsAt))
                            })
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
                if (listOf(data.progress.error, data.review.error, data.schedule.error, data.week.error).any { it != null })
                    StudyButton(stringResource(R.string.ui_tai_lai_du_lieu), { if (user != null) home.load(selected, user, reviewEnabled, plannerEnabled) }, enabled = !homeState.refreshing)
            }
        }
    }
}
