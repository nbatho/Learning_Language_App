package com.example.languagelearning.feature.planner

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PlannerRepository
import com.example.languagelearning.feature.course.StudyAccess
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes
import com.example.languagelearning.feature.review.navigation.ReviewRoutes
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

@Composable
internal fun PlannerRoute(actions: ScreenActions, repository: PlannerRepository, user: User?, course: Course?,
    taskId: String?, scheduledAt: String?) {
    StudyAccess(user != null, actions) {
        if (course == null || user == null) {
            StudyScreen {
                V2TopBar("Học tập", "Kế hoạch học", actions.back)
                StudyText("Chọn một khóa học đã ghi danh để lập kế hoạch.")
                StudyButton("Khóa học của bạn", { actions.navigate(CourseRoutes.MyCourses) })
            }
        } else {
            val model: PlannerViewModel = viewModel(key = "planner:${user.id}:${course.id}:$taskId", factory = viewModelFactory {
                initializer { PlannerViewModel(repository, course.id, user.timezone,
                    scheduledAt?.let { runCatching { Instant.parse(it) }.getOrNull() }) }
            })
            PlannerScreen(course, taskId, model, actions)
        }
    }
}

@Composable
private fun PlannerScreen(course: Course, taskId: String?, model: PlannerViewModel, actions: ScreenActions) {
    val state by model.state.collectAsStateWithLifecycle()
    val plan = state.plan
    var selectedTask by rememberSaveable(taskId) { mutableStateOf(taskId) }
    var confirmation by rememberSaveable { mutableStateOf<String?>(null) }
    BackHandler(enabled = state.step != 0, onBack = model::closeEditor)
    StudyScreen {
        V2TopBar(course.title, when (state.step) {
            1 -> "Mục tiêu học tập"
            2 -> "Khi nào bạn rảnh?"
            3 -> "Xếp lịch học"
            else -> "Kế hoạch của bạn"
        }, if (state.step == 0) actions.back else model::closeEditor)
        RequestStatus(state.loading, state.error, "Tải lại", { model.reload() }, loadingMessage = "Đang tải kế hoạch…")
        if (state.loading) return@StudyScreen
        when (state.step) {
            1 -> PlanGoals(plan, model, state.busy)
            2 -> if (plan != null) PlanAvailability(plan, model, state.busy)
            3 -> {
                StudyText("Xếp các buổi học từ ${state.from} đến ${state.from.plusDays(6)} theo giờ rảnh của bạn.")
                StudyButton("Tạo lịch tuần này", model::generate, enabled = !state.busy)
            }
            else -> {
                if (plan == null || plan.isClosed) {
                    if (plan != null) StudyText("${planStatus(plan.status)} · ${plan.completedTasks}/${plan.totalTasks} buổi đã hoàn thành")
                    StudyButton("Tạo kế hoạch", model::editGoals, enabled = !state.busy && (plan != null || state.error == null))
                }
                if (plan != null) {
                    StudyText("${planStatus(plan.status)} · ${plan.weeklyMinutes} phút/tuần · đến ${plan.targetDate}")
                    StudyText("${state.from} – ${state.from.plusDays(6)} · ${plan.timezone}", color = StudyColor.Muted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudyButton("Tuần trước", { model.moveWeek(-1) }, Modifier.weight(1f), enabled = !state.busy)
                        StudyButton("Tuần sau", { model.moveWeek(1) }, Modifier.weight(1f), enabled = !state.busy)
                    }
                    val focus = state.tasks.firstOrNull { it.id == selectedTask }
                    if (taskId != null && selectedTask == taskId && focus == null && state.error == null && !state.busy)
                        StudyText("Buổi học trong thông báo không còn trong lịch.", color = StudyColor.Muted)
                    if (state.tasks.isEmpty() && state.error == null) StudyText("Chưa có buổi học trong khoảng này.")
                    if (focus != null) TaskDetails(focus, plan, state.busy, model, course, actions)
                    state.tasks.filterNot { it.id == focus?.id }.forEach { task ->
                        StudyNavigationRow(task.title, "${taskTime(task, plan)} · ${planStatus(task.status)}", { selectedTask = task.id })
                    }
                    if (!plan.isClosed) {
                        StudyButton("Sửa mục tiêu", model::editGoals, enabled = !state.busy)
                        StudyButton("Sửa giờ rảnh", model::editAvailability, enabled = !state.busy)
                        if (plan.status in setOf("draft", "active")) StudyButton("Xếp lịch tuần này", model::generate, enabled = !state.busy)
                        if (plan.status in setOf("active", "paused")) StudyButton(
                            if (plan.status == "paused") "Tiếp tục" else "Tạm dừng", {
                                if (plan.status == "paused") model.togglePause(plan) else confirmation = "pause"
                            }, enabled = !state.busy)
                        if (plan.status == "draft") StudyButton("Xóa bản nháp", { confirmation = "delete" }, enabled = !state.busy)
                        else StudyButton("Hoàn thành kế hoạch", { confirmation = "complete" }, enabled = !state.busy)
                        StudyButton("Hủy kế hoạch", { confirmation = "cancel" }, enabled = !state.busy)
                    }
                }
                StudyNavigationRow("Nhắc học và giờ yên lặng", "Cài đặt thông báo", { actions.navigate(ProfileRoutes.Notifications) })
            }
        }
    }
    if (plan != null) confirmation?.let { action ->
        val (label, body) = when (action) {
            "delete" -> "Xóa bản nháp" to "Mục tiêu và giờ rảnh trong bản nháp sẽ bị xóa."
            "complete" -> "Hoàn thành kế hoạch" to "Kế hoạch sẽ đóng và các buổi chưa học sẽ không còn trong lịch."
            "pause" -> "Tạm dừng kế hoạch" to "Bạn có thể tiếp tục kế hoạch và học các buổi đã lên lịch sau."
            else -> "Hủy kế hoạch" to "Các buổi chưa học sẽ bị hủy. Tiến độ đã ghi nhận vẫn được lưu."
        }
        AlertDialog(onDismissRequest = { confirmation = null }, title = { StudyText("$label?") },
            text = { StudyText(body) },
            confirmButton = { TextButton(onClick = {
                confirmation = null
                if (action == "pause") model.togglePause(plan) else model.closePlan(plan, action)
            }) { StudyText(label) } },
            dismissButton = { TextButton(onClick = { confirmation = null }) { StudyText("Quay lại") } })
    }
}

@Composable
private fun PlanGoals(plan: StudyPlan?, model: PlannerViewModel, busy: Boolean) {
    val current = plan?.takeUnless { it.isClosed }
    var minutes by rememberSaveable(current?.id) { mutableStateOf(current?.weeklyMinutes?.toString().orEmpty()) }
    var date by rememberSaveable(current?.id) {
        val zone = runCatching { ZoneId.of(model.timezone) }.getOrElse { ZoneId.systemDefault() }
        mutableStateOf(current?.targetDate ?: LocalDate.now(zone).plusDays(30).toString())
    }
    StudyField("Phút học mỗi tuần", "60", "", minutes, { minutes = it }, keyboardType = KeyboardType.Number, enabled = !busy)
    StudyField("Ngày mục tiêu", "YYYY-MM-DD", "", date, { date = it }, enabled = !busy)
    StudyButton("Lưu và tiếp tục", { model.saveGoals(minutes, date) }, enabled = !busy)
}

@Composable
private fun PlanAvailability(plan: StudyPlan, model: PlannerViewModel, busy: Boolean) {
    var zone by rememberSaveable(plan.id) { mutableStateOf(plan.timezone) }
    var rows by rememberSaveable(plan.id) { mutableStateOf(plan.availability.joinToString("\n") { "${it.weekday} ${it.start} ${it.end}" }) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    StudyField("Múi giờ", "Asia/Ho_Chi_Minh", "", zone, { zone = it }, enabled = !busy)
    StudyField("Các khung giờ rảnh", "1 19:00 20:00", "Mỗi dòng gồm thứ (1 = thứ Hai, 7 = Chủ nhật), giờ bắt đầu và giờ kết thúc.",
        rows, { rows = it; error = null }, multiline = true, enabled = !busy, error = error)
    StudyButton("Lưu giờ rảnh", {
        val windows = rows.lineSequence().filter(String::isNotBlank).map { line ->
            val parts = line.trim().split(Regex("\\s+"))
            if (parts.size != 3) null else parts[0].toIntOrNull()?.let { ScheduleWindow(it, parts[1], parts[2]) }
        }.toList()
        if (windows.any { it == null }) error = "Nhập mỗi khung theo dạng 1 19:00 20:00."
        else model.saveAvailability(zone, windows.filterNotNull())
    }, enabled = !busy)
}

@Composable
private fun TaskDetails(task: PlanTask, plan: StudyPlan, busy: Boolean, model: PlannerViewModel, course: Course, actions: ScreenActions) {
    StudyText(task.title, size = 20)
    StudyText("${taskTime(task, plan)} · ${task.estimatedMinutes} phút · ${planStatus(task.status)}")
    if (task.status !in setOf("scheduled", "missed") || plan.status != "active") return
    val route = when (task.kind) {
        "lesson" -> task.lessonId?.let { "${if (course.languageCode == "en") LessonRoutes.EnglishLesson else LessonRoutes.LessonOverview}?courseId=${course.id}&lessonId=$it" }
        "review" -> if (course.languageCode == "en") ReviewRoutes.AcademicReview else ReviewRoutes.ReviewHome
        "assessment" -> AssessmentRoutes.AssessmentHome
        "pronunciation" -> PracticeRoutes.Pronunciation
        else -> null
    }
    if (route != null) StudyButton(if (task.kind == "assessment") "Làm bài kiểm tra" else "Vào học", { actions.navigate(route) }, enabled = !busy)
    if (task.fixed) {
        StudyText("Bài kiểm tra theo hạn nộp của bài được giao nên không dời, bỏ qua hay hủy được.", size = 13, color = StudyColor.Muted)
        return
    }
    var open by rememberSaveable(task.id) { mutableStateOf(false) }
    var taskAction by rememberSaveable(task.id) { mutableStateOf<Boolean?>(null) }
    if (open) {
        var start by rememberSaveable(task.id) { mutableStateOf(taskTime(task, plan)) }
        StudyField("Giờ mới (${plan.timezone})", "YYYY-MM-DD HH:mm", "", start, { start = it }, enabled = !busy)
        StudyButton("Lưu lịch mới", { model.reschedule(task, start) }, enabled = !busy)
    } else StudyButton("Dời buổi học", { open = true }, enabled = !busy)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StudyButton("Bỏ qua", { taskAction = false }, Modifier.weight(1f), enabled = !busy)
        StudyButton("Hủy buổi", { taskAction = true }, Modifier.weight(1f), enabled = !busy)
    }
    taskAction?.let { cancel ->
        val label = if (cancel) "Hủy buổi" else "Bỏ qua buổi"
        AlertDialog(onDismissRequest = { taskAction = null }, title = { StudyText("$label?") },
            text = { StudyText("Buổi “${task.title}” sẽ không còn là buổi cần học trong lịch.") },
            confirmButton = { TextButton({ taskAction = null; model.changeTask(task, cancel) }) { StudyText(label) } },
            dismissButton = { TextButton({ taskAction = null }) { StudyText("Quay lại") } })
    }
}

internal fun taskTime(task: PlanTask, plan: StudyPlan): String = runCatching {
    Instant.parse(task.startsAt).atZone(ZoneId.of(plan.timezone)).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
}.getOrDefault("—")

private fun planStatus(status: String) = when (status) {
    "active" -> "Đang thực hiện"
    "paused" -> "Đã tạm dừng"
    "draft" -> "Bản nháp"
    "completed" -> "Đã hoàn thành"
    "cancelled" -> "Đã hủy"
    "missed" -> "Đã lỡ"
    "skipped" -> "Đã bỏ qua"
    else -> "Đã lên lịch"
}
