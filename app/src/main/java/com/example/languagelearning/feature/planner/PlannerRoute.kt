package com.example.languagelearning.feature.planner

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.Alignment
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.stringArrayResource
import com.example.languagelearning.R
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
                V2TopBar(stringResource(R.string.lookup_history_results_008), "Kế hoạch học", actions.back)
                StudyText(stringResource(R.string.ui_chon_mot_khoa_hoc_da_ghi_danh_de_lap_ke_hoach))
                StudyButton(stringResource(R.string.course_04_002), { actions.navigate(CourseRoutes.MyCourses) })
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
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.notice) {
        state.notice?.let { snackbar.showSnackbar(it); model.noticeShown() }
    }
    Box(Modifier.fillMaxSize()) {
        StudyScreen {
            V2TopBar(course.title, when (state.step) {
                1 -> "Mục tiêu học tập"
                2 -> "Khi nào bạn rảnh?"
                3 -> "Xếp lịch học"
                else -> "Kế hoạch của bạn"
            }, if (state.step == 0) actions.back else model::closeEditor)
            RequestStatus(state.loading, state.error, "Tải lại", { model.reload() }, loadingMessage = "Đang tải kế hoạch…")
            OperationStatus(state.operationError, null)
            if (state.loading) return@StudyScreen
            when (state.step) {
                1 -> PlanGoals(plan, model, state.busy, state.fieldErrors)
                2 -> if (plan != null) PlanAvailability(plan, model, state.busy, state.fieldErrors)
                3 -> {
                    StudyText("Xếp các buổi học từ ${displayScheduleDate(state.from)} đến ${displayScheduleDate(state.from.plusDays(6))} theo giờ rảnh của bạn.")
                    StudyButton(stringResource(R.string.ui_tao_lich_tuan_nay), model::generate, enabled = !state.busy)
                }
                else -> {
                    if (plan == null || plan.isClosed) {
                        if (plan != null) StudyText("${planStatus(plan.status)} · ${plan.completedTasks}/${plan.totalTasks} buổi đã hoàn thành")
                        StudyButton(stringResource(R.string.plan_01_001), model::editGoals, enabled = !state.busy && (plan != null || state.error == null))
                    }
                    if (plan != null) {
                        val target = runCatching { displayScheduleDate(LocalDate.parse(plan.targetDate)) }.getOrDefault("—")
                        StudyText("${planStatus(plan.status)} · ${plan.weeklyMinutes} phút/tuần · đến $target")
                        StudyText("${displayScheduleDate(state.from)} – ${displayScheduleDate(state.from.plusDays(6))}", color = StudyColor.Muted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StudyButton(stringResource(R.string.ui_tuan_truoc), { model.moveWeek(-1) }, Modifier.weight(1f), enabled = !state.busy)
                            StudyButton(stringResource(R.string.ui_tuan_sau), { model.moveWeek(1) }, Modifier.weight(1f), enabled = !state.busy)
                        }
                        val focus = state.tasks.firstOrNull { it.id == selectedTask }
                        if (taskId != null && selectedTask == taskId && focus == null && state.error == null && !state.busy)
                            StudyText(stringResource(R.string.ui_buoi_hoc_trong_thong_bao_khong_con_trong_lich), color = StudyColor.Muted)
                        if (state.tasks.isEmpty() && state.error == null && !state.busy) StudyText(stringResource(R.string.ui_chua_co_buoi_hoc_trong_khoang_nay))
                        if (focus != null) TaskDetails(focus, plan, state.busy, model, course, actions, state.fieldErrors[PlannerField.RESCHEDULE])
                        state.tasks.filterNot { it.id == focus?.id }.forEach { task ->
                            StudyNavigationRow(task.title, "${taskTime(task, plan)} · ${planStatus(task.status)}", { selectedTask = task.id })
                        }
                        if (!plan.isClosed) {
                            StudyButton(stringResource(R.string.ui_sua_muc_tieu), model::editGoals, enabled = !state.busy)
                            StudyButton(stringResource(R.string.ui_sua_gio_ranh), model::editAvailability, enabled = !state.busy)
                            if (plan.status in setOf("draft", "active")) StudyButton(stringResource(R.string.ui_xep_lich_tuan_nay), model::generate, enabled = !state.busy)
                            if (plan.status in setOf("active", "paused")) StudyButton(
                                if (plan.status == "paused") "Tiếp tục" else "Tạm dừng", {
                                    if (plan.status == "paused") model.togglePause(plan) else confirmation = "pause"
                                }, enabled = !state.busy)
                            if (plan.status == "draft") StudyButton(stringResource(R.string.ui_xoa_ban_nhap), { confirmation = "delete" }, enabled = !state.busy)
                            else StudyButton(stringResource(R.string.ui_hoan_thanh_ke_hoach), { confirmation = "complete" }, enabled = !state.busy)
                            StudyButton(stringResource(R.string.ui_huy_ke_hoach), { confirmation = "cancel" }, enabled = !state.busy)
                        }
                    }
                    StudyNavigationRow(stringResource(R.string.ui_nhac_hoc_va_gio_yen_lang), "Cài đặt thông báo", { actions.navigate(ProfileRoutes.Notifications) })
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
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
            dismissButton = { TextButton(onClick = { confirmation = null }) { StudyText(stringResource(R.string.profile_07_008)) } })
    }
}

@Composable
private fun PlanGoals(plan: StudyPlan?, model: PlannerViewModel, busy: Boolean, errors: Map<PlannerField, String>) {
    val current = plan?.takeUnless { it.isClosed }
    var minutes by rememberSaveable(current?.id) { mutableStateOf(current?.weeklyMinutes?.toString().orEmpty()) }
    var date by rememberSaveable(current?.id) {
        val zone = runCatching { ZoneId.of(model.timezone) }.getOrElse { ZoneId.systemDefault() }
        mutableStateOf(current?.targetDate ?: LocalDate.now(zone).plusDays(30).toString())
    }
    StudyField(stringResource(R.string.ui_phut_hoc_moi_tuan), "60", "", minutes, {
        minutes = it; model.clearFieldError(PlannerField.MINUTES)
    }, keyboardType = KeyboardType.Number, enabled = !busy, error = errors[PlannerField.MINUTES])
    val selectedDate = runCatching { LocalDate.parse(date) }.getOrNull()
    ScheduleDateField(stringResource(R.string.schedule_goal_date), selectedDate, {
        date = it.toString(); model.clearFieldError(PlannerField.DATE)
    }, enabled = !busy)
    OperationStatus(errors[PlannerField.DATE], null)
    StudyButton(stringResource(R.string.ui_luu_va_tiep_tuc), { model.saveGoals(minutes, date) }, enabled = !busy)
}

@Composable
private fun PlanAvailability(plan: StudyPlan, model: PlannerViewModel, busy: Boolean, errors: Map<PlannerField, String>) {
    var zone by rememberSaveable(plan.id) { mutableStateOf(plan.timezone.takeIf { it in ZoneId.getAvailableZoneIds() } ?: ZoneId.systemDefault().id) }
    val saver = remember { listSaver<List<ScheduleWindow>, String>(
        save = { windows -> windows.flatMap { listOf(it.weekday.toString(), it.start, it.end) } },
        restore = { values -> values.chunked(3).map { ScheduleWindow(it[0].toInt(), it[1], it[2]) } },
    ) }
    var windows by rememberSaveable(plan.id, stateSaver = saver) { mutableStateOf(plan.availability) }
    var day by rememberSaveable(plan.id) { mutableIntStateOf(1) }
    var start by rememberSaveable(plan.id) { mutableStateOf("19:00") }
    var end by rememberSaveable(plan.id) { mutableStateOf("20:00") }
    val labels = stringArrayResource(R.array.schedule_weekdays)
    ScheduleTimezoneField(zone, { zone = it; model.clearFieldError(PlannerField.TIMEZONE) }, enabled = !busy)
    OperationStatus(errors[PlannerField.TIMEZONE], null)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        labels.forEachIndexed { index, label ->
            FilterChip(day == index + 1, { day = index + 1 }, label = { StudyText(label) }, enabled = !busy)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ScheduleTimeField(stringResource(R.string.schedule_start), start, { start = it }, !busy, Modifier.weight(1f))
        ScheduleTimeField(stringResource(R.string.schedule_end), end, { end = it }, !busy, Modifier.weight(1f), allowEndOfDay = true)
    }
    if (end <= start) StudyText(stringResource(R.string.schedule_window_order), color = StudyColor.Error)
    StudyButton(stringResource(R.string.schedule_add_window), {
        windows = windows + ScheduleWindow(day, start, end)
        model.clearFieldError(PlannerField.WINDOWS)
    }, enabled = !busy && end > start && windows.size < 50)
    windows.withIndex().sortedWith(compareBy({ it.value.weekday }, { it.value.start })).forEach { (index, window) ->
        if (window.weekday in 1..7) TextButton({
            windows = windows.filterIndexed { row, _ -> row != index }
            model.clearFieldError(PlannerField.WINDOWS)
        }, enabled = !busy) {
            StudyText(stringResource(R.string.schedule_remove_window, labels[window.weekday - 1], window.start, window.end))
        }
    }
    OperationStatus(errors[PlannerField.WINDOWS], null)
    StudyButton(stringResource(R.string.schedule_save_availability), { model.saveAvailability(zone, windows) }, enabled = !busy)
}

@Composable
private fun TaskDetails(task: PlanTask, plan: StudyPlan, busy: Boolean, model: PlannerViewModel, course: Course, actions: ScreenActions,
    rescheduleError: String?) {
    StudyText(task.title, size = 20)
    StudyText("${taskTime(task, plan)} · ${task.estimatedMinutes} phút · ${planStatus(task.status)}")
    if (task.status !in setOf("scheduled", "missed") || plan.status != "active") return
    val route = taskOpeningRoute(task, course)
    if (route != null) StudyButton(if (task.kind == "assessment") "Làm bài kiểm tra" else "Vào học", { actions.navigate(route) }, enabled = !busy)
    if (task.fixed) {
        StudyText(stringResource(R.string.ui_bai_kiem_tra_theo_han_nop_cua_bai_duoc_giao_nen_khong_d), size = 13, color = StudyColor.Muted)
        return
    }
    var open by rememberSaveable(task.id) { mutableStateOf(false) }
    var taskAction by rememberSaveable(task.id) { mutableStateOf<Boolean?>(null) }
    if (open) {
        val current = runCatching { Instant.parse(task.startsAt).atZone(ZoneId.of(plan.timezone)) }.getOrNull()
        var day by rememberSaveable(task.id) { mutableStateOf(current?.toLocalDate()?.toString().orEmpty()) }
        var time by rememberSaveable(task.id) { mutableStateOf(current?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: "19:00") }
        val selected = runCatching { LocalDate.parse(day) }.getOrNull()
        ScheduleDateField(stringResource(R.string.schedule_new_date), selected, {
            day = it.toString(); model.clearFieldError(PlannerField.RESCHEDULE)
        }, enabled = !busy)
        ScheduleTimeField(stringResource(R.string.schedule_new_time), time, {
            time = it; model.clearFieldError(PlannerField.RESCHEDULE)
        }, enabled = !busy)
        OperationStatus(rescheduleError, null)
        StudyButton(stringResource(R.string.schedule_save_new_time), { model.reschedule(task, "$day $time") }, enabled = !busy && selected != null)
    } else StudyButton(stringResource(R.string.ui_doi_buoi_hoc), { open = true }, enabled = !busy)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StudyButton(stringResource(R.string.ui_bo_qua), { taskAction = false }, Modifier.weight(1f), enabled = !busy)
        StudyButton(stringResource(R.string.ui_huy_buoi), { taskAction = true }, Modifier.weight(1f), enabled = !busy)
    }
    taskAction?.let { cancel ->
        val label = if (cancel) "Hủy buổi" else "Bỏ qua buổi"
        AlertDialog(onDismissRequest = { taskAction = null }, title = { StudyText("$label?") },
            text = { StudyText("Buổi “${task.title}” sẽ không còn là buổi cần học trong lịch.") },
            confirmButton = { TextButton({ taskAction = null; model.changeTask(task, cancel) }) { StudyText(label) } },
            dismissButton = { TextButton({ taskAction = null }) { StudyText(stringResource(R.string.profile_07_008)) } })
    }
}

internal fun taskOpeningRoute(task: PlanTask, course: Course): String? = when (task.kind) {
    "lesson" -> task.lessonId?.let {
        val destination = if (course.languageCode == "en") LessonRoutes.EnglishLesson else LessonRoutes.LessonOverview
        "$destination?courseId=${course.id}&lessonId=$it"
    }
    "review" -> if (course.languageCode == "en") ReviewRoutes.AcademicReview else ReviewRoutes.ReviewHome
    "assessment" -> task.assessmentId?.let { "${AssessmentRoutes.AssessmentHome}?courseId=${course.id}&assessmentId=$it" }
    "pronunciation" -> task.pronunciationTaskId?.let { "${PracticeRoutes.Pronunciation}?courseId=${course.id}&pronunciationTaskId=$it" }
    else -> null
}

internal fun taskTime(task: PlanTask, plan: StudyPlan): String = runCatching {
    val local = Instant.parse(task.startsAt).atZone(ZoneId.of(plan.timezone))
    "${displayScheduleDate(local.toLocalDate())} · ${local.format(DateTimeFormatter.ofPattern("HH:mm"))}"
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
