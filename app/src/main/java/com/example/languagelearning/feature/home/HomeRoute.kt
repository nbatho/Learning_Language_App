package com.example.languagelearning.feature.home

import androidx.compose.runtime.*
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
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
            StudyNavigationRow(selected?.title ?: if (language == "en") "Tiếng Anh" else "Tiếng Trung",
                "Chuyển khóa học", { actions.navigate(CourseRoutes.SwitchCourse) })
            RequestStatus((state.loading && !state.loaded) || (state.loaded && dashboard == null && homeState.refreshing), state.error, "Tải lại", { viewModel.load(true) },
                loadingMessage = "Đang tải dữ liệu học tập…")
            if (state.loaded && state.error == null && dashboard == null && !homeState.refreshing && user != null)
                StudyButton("Tải lại dữ liệu", { home.load(selected, user, reviewEnabled, plannerEnabled) })
            if (state.loaded && state.error == null) {
                if (selected == null) {
                    StudyText("Bạn chưa ghi danh khóa học trong ngôn ngữ này.")
                    StudyButton("Tìm khóa học", { actions.navigate(CourseRoutes.ChooseCourse) })
                } else StudyPanel(color = StudyColor.Surface, border = StudyColor.Outline) {
                    StudyText(selected.title, size = 20, weight = FontWeight.ExtraBold)
                    dashboard?.progress?.value?.let { CourseCompletion(it) }
                    OperationStatus(dashboard?.progress?.error, null)
                    StudyButton("Tiếp tục học", {
                        onChooseCourse(selected)
                        actions.navigate("${lessonsRoute(selected)}?courseId=${selected.id}")
                    })
                }
            }
            dashboard?.let { data ->
                if (reviewEnabled) {
                    data.review.value?.let { schedule ->
                        V2ActionRow("Ôn tập", "${schedule.dueCount} thẻ đến hạn", "d6388.svg", {
                            actions.navigate(if (language == "en") ReviewRoutes.AcademicReview else ReviewRoutes.ReviewHome)
                        })
                    }
                    OperationStatus(data.review.error, null)
                }
                if (plannerEnabled && selected != null) {
                    data.schedule.value?.let { schedule ->
                        if (schedule.tasks.isEmpty()) StudyNavigationRow("Lịch học hôm nay", "Chưa có buổi học", { actions.navigate(PlannerRoutes.CurrentPlan) })
                        else schedule.tasks.forEach { task ->
                            val time = Instant.parse(task.startsAt).atZone(ZoneId.of(schedule.timezone)).format(DateTimeFormatter.ofPattern("HH:mm"))
                            StudyNavigationRow(task.title, "$time · ${task.estimatedMinutes} phút", {
                                actions.navigate(PlannerRoutes.task(selected.id, task.id, task.startsAt))
                            })
                        }
                    }
                    OperationStatus(data.schedule.error, null)
                }
                data.week.value?.let { stats ->
                    StudyNavigationRow("Tuần này", "${stats.activeSeconds / 60} phút học · ${stats.completedLessons} bài · ${stats.reviewedLexemes} từ đã ôn",
                        { actions.navigate(ProgressRoutes.Weekly) })
                }
                OperationStatus(data.week.error, null)
                if (listOf(data.progress.error, data.review.error, data.schedule.error, data.week.error).any { it != null })
                    StudyButton("Tải lại dữ liệu", { if (user != null) home.load(selected, user, reviewEnabled, plannerEnabled) }, enabled = !homeState.refreshing)
            }
        }
    }
}
