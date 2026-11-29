package com.example.languagelearning.feature.planner

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PlannerRepository
import com.example.languagelearning.feature.course.StudyAccess
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes
import com.example.languagelearning.feature.review.navigation.ReviewRoutes
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

internal val LocalPlannerEditor = staticCompositionLocalOf<(Boolean) -> Unit> { {} }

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
    var movingTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    val movingTask = state.tasks.firstOrNull { it.id == movingTaskId }
    val paused = plan?.status == "paused"
    val pauseConfirmation = confirmation == "pause" && plan != null && !paused
    val hideTabs = state.step != 0 || pauseConfirmation || movingTask != null
    val setEditor = LocalPlannerEditor.current
    DisposableEffect(hideTabs, setEditor) {
        setEditor(hideTabs)
        onDispose { setEditor(false) }
    }
    val back: () -> Unit = {
        if (!state.busy) when {
            pauseConfirmation -> confirmation = null
            movingTask != null -> { movingTaskId = null; model.clearFieldError(PlannerField.RESCHEDULE) }
            state.step >= 3 && plan != null -> model.editAvailability()
            else -> model.closeEditor()
        }
    }
    BackHandler(enabled = hideTabs, onBack = back)
    LaunchedEffect(state.notice) {
        if (state.notice == "Đã dời buổi học.") movingTaskId = null
    }
    LaunchedEffect(paused) { if (paused) confirmation = null }
    Box(Modifier.fillMaxSize()) {
        when {
            pauseConfirmation -> PauseConfirmation(state, back) { model.togglePause(plan) }
            movingTask != null && plan != null -> ReschedulePlanTask(movingTask, plan, state, model, back)
            state.step == 1 -> PlanGoals(course, plan, model, state, back)
            state.step == 2 && plan != null -> PlanAvailability(plan, model, state, back)
            state.step == 3 && plan != null -> PlanPreview(plan, model, state, back)
            state.step == 4 && plan != null -> InsufficientPlanTime(plan, model, state, back)
            paused -> PausedPlan(course, plan, state, actions, model) { confirmation = it }
            else -> PlanBoard(course, plan, state, model, actions, taskId, selectedTask,
                onSelect = { selectedTask = it }, onMove = { movingTaskId = it }, onConfirm = { confirmation = it })
        }
    }
    if (plan != null) confirmation?.takeUnless { it == "pause" }?.let { action ->
        val (label, body) = when (action) {
            "delete" -> "Xóa bản nháp" to "Mục tiêu và giờ rảnh trong bản nháp sẽ bị xóa."
            "complete" -> "Hoàn thành kế hoạch" to "Kế hoạch sẽ đóng và các buổi chưa học sẽ không còn trong lịch."
            else -> "Hủy kế hoạch" to "Các buổi chưa học sẽ bị hủy. Tiến độ đã ghi nhận vẫn được lưu."
        }
        AlertDialog(onDismissRequest = { confirmation = null }, title = { StudyText("$label?") },
            text = { StudyText(body) },
            confirmButton = { TextButton(onClick = { confirmation = null; model.closePlan(plan, action) }) { StudyText(label) } },
            dismissButton = { TextButton(onClick = { confirmation = null }) { StudyText(stringResource(R.string.profile_07_008)) } })
    }
}

@Composable
private fun PlanBoard(course: Course, plan: StudyPlan?, state: PlannerState, model: PlannerViewModel,
    actions: ScreenActions, requestedTask: String?, selectedTask: String?, onSelect: (String) -> Unit,
    onMove: (String) -> Unit, onConfirm: (String) -> Unit) {
    val intro = plan == null || plan.isClosed
    StudyScreen(gap = 14, footer = if (intro && state.error == null && !state.loading) ({
        StudyButton("Tạo kế hoạch", model::editGoals, enabled = !state.busy)
    }) else null) {
        PlanHeading(course, if (intro) "Học theo nhịp của bạn" else "Kế hoạch của bạn",
            if (intro) "Mục tiêu rõ ràng, lịch học vừa sức." else planCaption(requireNotNull(plan)), actions.back)
        PlanStatus(state, model)
        if (state.loading && plan == null) return@StudyScreen
        if (intro) {
            PlanCard("Mục tiêu", "Đặt mục tiêu học tập", "Bạn chọn hạn và thời gian rảnh.", "b4402.svg", accent = StudyColor.Outline)
            PlanCard("Lịch học", "Nhẹ nhàng, đều đặn", "Bạn có thể xem lịch đề xuất trước khi xác nhận.", "d6388.svg", StudyColor.WarningTint)
            if (plan != null) PlanCard("Kế hoạch trước", planStatus(plan.status),
                "${plan.completedTasks} / ${plan.totalTasks} buổi đã hoàn thành", "18933.svg", StudyColor.Track)
        } else {
            val focus = state.tasks.firstOrNull { it.id == selectedTask }
            val firstScheduled = state.tasks.firstOrNull { it.status == "scheduled" }?.id
            state.tasks.sortedBy { it.status != "scheduled" }.forEach { task ->
                val time = taskTime(task, plan)
                val missed = task.status == "missed"
                PlanCard(if (missed) "Bỏ lỡ · $time" else time, task.title,
                    "${task.estimatedMinutes} phút · ${planStatus(task.status)}",
                    if (missed) "eb3d3.svg" else "9b316.svg",
                    badge = if (missed) StudyColor.WarningTint else StudyColor.Highlight,
                    accent = when { missed -> StudyColor.Warning; task.id == firstScheduled -> StudyColor.Outline; else -> StudyColor.Border },
                    surface = if (missed) StudyColor.WarningTint else StudyColor.Surface, onClick = { onSelect(task.id) })
                if (focus?.id == task.id) TaskDetails(task, plan, state.busy, model, course, actions) { onMove(task.id) }
            }
            if (requestedTask != null && selectedTask == requestedTask && focus == null && state.error == null && !state.busy)
                StudyText(stringResource(R.string.ui_buoi_hoc_trong_thong_bao_khong_con_trong_lich), color = StudyColor.Muted)
            if (state.tasks.isEmpty() && !state.loading && state.error == null)
                StudyText(stringResource(R.string.ui_chua_co_buoi_hoc_trong_khoang_nay), color = StudyColor.Muted)
            PlanActions(plan, state, model, actions, onConfirm)
        }
    }
}

@Composable
private fun PlanActions(plan: StudyPlan, state: PlannerState, model: PlannerViewModel,
    actions: ScreenActions, onConfirm: (String) -> Unit) {
    V2ActionRow("Sửa mục tiêu học tập", "Đổi hạn và số phút mỗi tuần", "46ec2.svg", model::editGoals, tone = StudyColor.Track)
    V2ActionRow("Sửa giờ rảnh", "Đổi ngày và khung giờ", "18933.svg", model::editAvailability, tone = StudyColor.Track)
    V2ActionRow(stringResource(R.string.ui_nhac_hoc_va_gio_yen_lang), "Cài đặt thông báo", "56c61.svg",
        { actions.navigate(ProfileRoutes.Notifications) }, tone = StudyColor.Track)
    if (plan.status == "active") V2ActionRow("Tạm dừng kế hoạch", "Giữ nhiệm vụ đã hoàn thành", "7b2c8.svg",
        { onConfirm("pause") }, tone = StudyColor.WarningTint)
    if (plan.status != "paused") V2ActionRow("Xem lịch đề xuất", "Xếp thêm buổi trong khoảng đang xem", "9b316.svg",
        { model.previewSchedule() }, tone = StudyColor.Track)
    StudyText("${displayScheduleDate(state.from)} – ${displayScheduleDate(state.from.plusDays(6))}", size = 13, color = StudyColor.Muted)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StudyButton(stringResource(R.string.ui_tuan_truoc), { model.moveWeek(-1) }, Modifier.weight(1f), background = StudyColor.Surface, enabled = !state.busy)
        StudyButton(stringResource(R.string.ui_tuan_sau), { model.moveWeek(1) }, Modifier.weight(1f), background = StudyColor.Surface, enabled = !state.busy)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val draft = plan.status == "draft"
        StudyButton(stringResource(if (draft) R.string.ui_xoa_ban_nhap else R.string.ui_hoan_thanh_ke_hoach),
            { onConfirm(if (draft) "delete" else "complete") }, Modifier.weight(1f), background = StudyColor.Surface, enabled = !state.busy)
        StudyButton(stringResource(R.string.ui_huy_ke_hoach), { onConfirm("cancel") }, Modifier.weight(1f),
            background = StudyColor.Surface, enabled = !state.busy)
    }
}

@Composable
private fun PlanHeading(course: Course, title: String, subtitle: String, back: () -> Unit) {
    Box {
        Column(Modifier.padding(end = 54.dp)) { StudyHeader("${course.title} · Kế hoạch", title, subtitle) }
        Box(Modifier.align(Alignment.TopEnd)) { V2BackButton(back) }
    }
}

@Composable
private fun PlanStatus(state: PlannerState, model: PlannerViewModel) {
    RequestStatus(state.loading, state.error, "Tải lại", { model.reload() }, loadingMessage = "Đang tải kế hoạch…")
    OperationStatus(state.operationError, state.notice)
}

private fun planCaption(plan: StudyPlan): String {
    val target = runCatching { displayScheduleDate(LocalDate.parse(plan.targetDate)) }.getOrDefault("—")
    return "${plan.weeklyMinutes} phút/tuần · hạn $target · ${planStatus(plan.status)}"
}

@Composable
private fun PlanCard(context: String, title: String, detail: String, icon: String, badge: StudyColor = StudyColor.Highlight,
    accent: StudyColor = StudyColor.Border, surface: StudyColor = StudyColor.Surface, onClick: (() -> Unit)? = null) {
    StudyPanel(color = surface, border = accent, gap = 10, onClick = onClick) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            V2IconBadge(icon, badge)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                StudyText(context, size = 12, lineHeight = 16, weight = FontWeight.Bold, color = StudyColor.Muted)
                StudyText(title, size = 16, lineHeight = 22, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            }
        }
        if (detail.isNotBlank()) StudyText(detail, size = 14, lineHeight = 20, color = StudyColor.Text)
    }
}

@Composable
private fun PlanWizardTop(title: String, step: Int, back: () -> Unit) {
    V2TopBar("Tạo kế hoạch", title, back) {
        Row(Modifier.background(StudyColor.Track.resolve(), CircleShape).padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            V2Asset("71f6a.svg", Modifier.size(18.dp))
            StudyText("$step / 3", size = 14, lineHeight = 20, weight = FontWeight.ExtraBold)
        }
    }
    StudyProgress(step / 3f)
}

@Composable
private fun PlanGoals(course: Course, plan: StudyPlan?, model: PlannerViewModel, state: PlannerState, back: () -> Unit) {
    val current = plan?.takeUnless { it.isClosed }
    var minutes by rememberSaveable(current?.id) { mutableStateOf(current?.weeklyMinutes?.toString().orEmpty()) }
    var cycle by rememberSaveable(current?.id) { mutableStateOf(current?.assessmentCycle) }
    var date by rememberSaveable(current?.id) {
        val zone = runCatching { ZoneId.of(model.timezone) }.getOrElse { ZoneId.systemDefault() }
        mutableStateOf(current?.targetDate ?: LocalDate.now(zone).plusDays(30).toString())
    }
    StudyScreen(gap = 14, topPadding = 12, footer = {
        StudyButton("Chọn thời gian rảnh", { model.saveGoals(minutes, date, cycle) }, loading = state.busy)
    }) {
        PlanWizardTop("Mục tiêu học tập", 1, back)
        PlanStatus(state, model)
        StudyField(stringResource(R.string.ui_phut_hoc_moi_tuan), "60", course.title, minutes, {
            minutes = it; model.clearFieldError(PlannerField.MINUTES)
        }, keyboardType = KeyboardType.Number, enabled = !state.busy, error = state.fieldErrors[PlannerField.MINUTES])
        val selectedDate = runCatching { LocalDate.parse(date) }.getOrNull()
        ScheduleDateField(stringResource(R.string.schedule_goal_date), selectedDate, {
            date = it.toString(); model.clearFieldError(PlannerField.DATE)
        }, enabled = !state.busy)
        OperationStatus(state.fieldErrors[PlannerField.DATE], null)
        StudyText("Kiểm tra định kỳ", size = 16, weight = FontWeight.ExtraBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("weekly" to "Mỗi tuần", "monthly" to "Mỗi tháng", "none" to "Không").forEach { (option, label) ->
                FilterChip(cycle == option, { cycle = option }, label = { StudyText(label, size = 13) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = StudyColor.Highlight.resolve(),
                        selectedLabelColor = StudyColor.Heading.resolve()), shape = CircleShape, enabled = !state.busy)
            }
        }
        StudyText("Tùy chọn được lưu cùng mục tiêu. Các bài đã được giao được xếp theo hạn nộp.",
            size = 13, lineHeight = 18, color = StudyColor.Muted)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanAvailability(plan: StudyPlan, model: PlannerViewModel, state: PlannerState, back: () -> Unit) {
    var zone by rememberSaveable(plan.id) { mutableStateOf(plan.timezone) }
    val saver = remember { listSaver<List<ScheduleWindow>, String>(
        save = { windows -> windows.flatMap { listOf(it.weekday.toString(), it.start, it.end) } },
        restore = { values -> values.chunked(3).map { ScheduleWindow(it[0].toInt(), it[1], it[2]) } },
    ) }
    var windows by rememberSaveable(plan.id, stateSaver = saver) { mutableStateOf(plan.availability) }
    var days by rememberSaveable(plan.id) { mutableStateOf(arrayListOf(1)) }
    var editing by rememberSaveable(plan.id) { mutableStateOf(false) }
    var editingZone by rememberSaveable(plan.id) { mutableStateOf(false) }
    var expandedWindow by rememberSaveable(plan.id) { mutableStateOf<String?>(null) }
    var start by rememberSaveable(plan.id) { mutableStateOf("19:00") }
    var end by rememberSaveable(plan.id) { mutableStateOf("19:30") }
    val labels = stringArrayResource(R.array.schedule_weekdays)
    StudyScreen(gap = 14, topPadding = 12, footer = {
        StudyButton("Xem lịch đề xuất", { model.saveAvailability(zone, windows) },
            enabled = windows.isNotEmpty() && !editing, loading = state.busy)
    }) {
        PlanWizardTop("Khi nào bạn rảnh?", 2, back)
        PlanStatus(state, model)
        TextButton({ editingZone = !editingZone }, enabled = !state.busy) {
            V2Asset("5bf0d.svg", Modifier.size(16.dp))
            StudyText(zone, Modifier.padding(start = 8.dp), size = 13, color = StudyColor.Muted)
        }
        if (editingZone) ScheduleTimezoneField(zone, { zone = it; model.clearFieldError(PlannerField.TIMEZONE) }, enabled = !state.busy)
        OperationStatus(state.fieldErrors[PlannerField.TIMEZONE], null)
        StudyText("Ngày trong tuần", size = 16, weight = FontWeight.ExtraBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..7).forEach { day ->
                val selected = if (editing) day in days else windows.any { it.weekday == day }
                FilterChip(selected, {
                    if (!editing) { days = arrayListOf(day); editing = true }
                    else days = ArrayList(if (selected) days - day else days + day)
                }, enabled = !state.busy, label = { StudyText(if (day == 7) "CN" else "T${day + 1}", size = 14) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = StudyColor.Highlight.resolve(),
                        selectedLabelColor = StudyColor.Heading.resolve()), shape = CircleShape)
            }
        }
        StudyText("Khung giờ", size = 16, weight = FontWeight.ExtraBold)
        windows.groupBy { it.start to it.end }.entries.forEachIndexed { index, (time, group) ->
            val key = "${time.first} – ${time.second}"
            val expanded = expandedWindow == key
            PlanOption(key, group.joinToString(" · ") { labels[it.weekday - 1] },
                !editing && (expanded || (expandedWindow == null && index == 0))) {
                if (!state.busy) expandedWindow = if (expanded) null else key
            }
            if (expanded) TextButton({
                windows = windows - group.toSet()
                expandedWindow = null
                model.clearFieldError(PlannerField.WINDOWS)
            }, enabled = !state.busy) { StudyText("Xóa khung giờ này", size = 13, color = StudyColor.Error) }
        }
        V2ActionRow("Thêm khung giờ", "Khung giờ trùng sẽ được gộp", "e3eea.svg",
            { if (!state.busy) editing = true }, tone = StudyColor.Track)
        if (editing) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScheduleTimeField(stringResource(R.string.schedule_start), start, { start = it }, !state.busy, Modifier.weight(1f))
                ScheduleTimeField(stringResource(R.string.schedule_end), end, { end = it }, !state.busy, Modifier.weight(1f), allowEndOfDay = true)
            }
            if (end <= start) StudyText(stringResource(R.string.schedule_window_order), color = StudyColor.Error)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudyButton("Đóng", { editing = false }, Modifier.weight(1f), background = StudyColor.Surface)
                StudyButton("Thêm vào lịch", {
                    windows = mergeWindows(windows + days.map { ScheduleWindow(it, start, end) })
                    model.clearFieldError(PlannerField.WINDOWS); editing = false
                }, Modifier.weight(1f), enabled = !state.busy && days.isNotEmpty() && end > start && windows.size + days.size <= 50)
            }
        }
        OperationStatus(state.fieldErrors[PlannerField.WINDOWS], null)
    }
}

private fun mergeWindows(windows: List<ScheduleWindow>): List<ScheduleWindow> {
    val merged = mutableListOf<ScheduleWindow>()
    for (window in windows.sortedWith(compareBy(ScheduleWindow::weekday, ScheduleWindow::start))) {
        val last = merged.lastOrNull()
        if (last != null && last.weekday == window.weekday && last.end > window.start) {
            merged[merged.lastIndex] = last.copy(end = maxOf(last.end, window.end))
        } else merged.add(window)
    }
    return merged
}

@Composable
private fun PlanOption(title: String, description: String, selected: Boolean, onClick: (() -> Unit)? = null) {
    StudyPanel(color = if (selected) StudyColor.BlueTint else StudyColor.Surface,
        border = if (selected) StudyColor.Blue else StudyColor.Border, gap = 3, verticalPadding = 12, onClick = onClick) {
        StudyText(title, size = 16, lineHeight = 22, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
        StudyText(description, size = 13, lineHeight = 18, color = StudyColor.Muted)
    }
}

@Composable
private fun PlanPreview(plan: StudyPlan, model: PlannerViewModel, state: PlannerState, back: () -> Unit) {
    StudyScreen(gap = 12, topPadding = 12, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton("Xác nhận kế hoạch", model::generate, loading = state.busy, enabled = state.preview?.isNotEmpty() != false)
            StudyButton("Sửa thời gian", model::editAvailability, background = StudyColor.Surface,
                border = StudyColor.Outline, enabled = !state.busy)
        }
    }) {
        PlanWizardTop("Lịch dành cho bạn", 3, back)
        PlanStatus(state, model)
        StudyText("Đề xuất chỉ áp dụng sau khi bạn xác nhận.", size = 14, color = StudyColor.Text)
        when {
            state.preview == null -> StudyText("Máy chủ hiện chưa hỗ trợ xem trước. Lịch chỉ được xếp khi xác nhận.", color = StudyColor.Muted)
            state.preview.isEmpty() -> StudyText("Chưa có buổi phù hợp trong khoảng này. Hãy sửa giờ rảnh hoặc mục tiêu.", color = StudyColor.Muted)
            else -> state.preview.sortedBy { it.startsAt }.forEach { task ->
                val (icon, tone) = when (task.kind) {
                    "assessment" -> "9bff2.svg" to StudyColor.BlueTint
                    "pronunciation" -> "46ec2.svg" to StudyColor.Track
                    else -> "87bd7.svg" to StudyColor.Highlight
                }
                PlanCard(localPlanTime(task.startsAt, plan.timezone), task.title, "${task.estimatedMinutes} phút", icon, tone)
            }
        }
    }
}

@Composable
private fun InsufficientPlanTime(plan: StudyPlan, model: PlannerViewModel, state: PlannerState, back: () -> Unit) {
    StudyScreen(gap = 16, topPadding = 12) {
        V2TopBar("Điều chỉnh kế hoạch", "Lịch hiện tại chưa đủ", back)
        PlanIcon("849ec.svg", StudyColor.WarningTint)
        PlanCenteredText("Cần thêm khoảng ${model.missingMinutes(plan)} phút mỗi tuần", "Mục tiêu và hạn chưa bị thay đổi.")
        PlanStatus(state, model)
        StudyText("Bạn muốn làm gì?", size = 16, weight = FontWeight.ExtraBold)
        V2ActionRow("Thêm thời gian rảnh", "Giữ nguyên mục tiêu", "94505.svg", model::editAvailability)
        V2ActionRow("Dời hạn hoàn thành", "Cập nhật ngày mục tiêu", "d6388.svg", model::editGoals, tone = StudyColor.WarningTint)
        V2ActionRow("Điều chỉnh mục tiêu", "Đổi số phút mỗi tuần", "24a97.svg", model::editGoals, tone = StudyColor.Track)
        TextButton({ model.previewSchedule(allowPartial = true) }, enabled = !state.busy) { StudyText("Xem lịch trong thời gian hiện có") }
    }
}

@Composable
private fun ColumnScope.PlanIcon(asset: String, tone: StudyColor) {
    Box(Modifier.align(Alignment.CenterHorizontally).size(96.dp).background(tone.resolve(), CircleShape),
        contentAlignment = Alignment.Center) { V2Asset(asset, Modifier.size(48.dp)) }
}

@Composable
private fun PlanCenteredText(title: String, description: String) {
    StudyText(title, Modifier.fillMaxWidth(), size = 24, lineHeight = 32, weight = FontWeight.ExtraBold, align = TextAlign.Center)
    StudyText(description, Modifier.fillMaxWidth(), size = 14, lineHeight = 20, color = StudyColor.Text, align = TextAlign.Center)
}

@Composable
private fun PauseConfirmation(state: PlannerState, back: () -> Unit, confirm: () -> Unit) {
    StudyScreen(centerContent = true, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton("Xác nhận tạm dừng", confirm, loading = state.busy)
            StudyButton("Tiếp tục kế hoạch", back, enabled = !state.busy, background = StudyColor.Surface, border = StudyColor.Surface)
        }
    }) {
        PlanIcon("e9b6a.svg", StudyColor.WarningTint)
        PlanCenteredText("Tạm dừng kế hoạch?", "Nhiệm vụ đã hoàn thành được giữ lại.")
        PlanCard("Nhắc học", "Ngừng nhắc các nhiệm vụ tạm dừng", "Bạn có thể tiếp tục bất cứ lúc nào.",
            "56c61.svg", StudyColor.Track, surface = StudyColor.Track)
        OperationStatus(state.operationError, null)
    }
}

@Composable
private fun PausedPlan(course: Course, plan: StudyPlan, state: PlannerState, actions: ScreenActions,
    model: PlannerViewModel, onConfirm: (String) -> Unit) {
    StudyScreen(gap = 16, footer = { StudyButton("Tiếp tục kế hoạch", { model.togglePause(plan) }, loading = state.busy) }) {
        PlanHeading(course, "Kế hoạch đã tạm dừng", "Bạn có thể tiếp tục khi sẵn sàng.", actions.back)
        PlanCard("Tiến độ", "Giữ nguyên tiến độ", "Các buổi đã hoàn thành vẫn được lưu.", "b7cee.svg",
            accent = StudyColor.PrimaryEdge, surface = StudyColor.Highlight)
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Border) {
            StudyText("Tiến độ đã giữ", size = 13, weight = FontWeight.Bold, color = StudyColor.Muted)
            HorizontalDivider(color = StudyColor.Border.resolve())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StudyText("Buổi hoàn thành", size = 14)
                StudyText("${plan.completedTasks} / ${plan.totalTasks}", size = 14, weight = FontWeight.ExtraBold)
            }
        }
        PlanStatus(state, model)
        PlanActions(plan, state, model, actions, onConfirm)
    }
}

private fun localPlanTime(instant: String, timezone: String): String = runCatching {
    val local = Instant.parse(instant).atZone(ZoneId.of(timezone))
    "${displayScheduleDate(local.toLocalDate())} · ${local.format(DateTimeFormatter.ofPattern("HH:mm"))}"
}.getOrDefault("—")

@Composable
private fun ReschedulePlanTask(task: PlanTask, plan: StudyPlan, state: PlannerState, model: PlannerViewModel, back: () -> Unit) {
    val options = remember(task.id, plan.version, state.tasks) { availableTimes(task, plan, state.tasks) }
    var chosen by rememberSaveable(task.id) { mutableStateOf(options.firstOrNull().orEmpty()) }
    var custom by rememberSaveable(task.id) { mutableStateOf(options.isEmpty()) }
    var day by rememberSaveable(task.id) { mutableStateOf(LocalDate.now(ZoneId.of(plan.timezone)).toString()) }
    var time by rememberSaveable(task.id) { mutableStateOf("19:00") }
    StudyScreen(gap = 16, topPadding = 12, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton("Xác nhận dời buổi", { model.reschedule(task, if (custom) "$day $time" else chosen) },
                loading = state.busy, enabled = custom || chosen.isNotEmpty())
            if (!custom) StudyButton("Chọn giờ khác", { custom = true; model.clearFieldError(PlannerField.RESCHEDULE) },
                enabled = !state.busy, background = StudyColor.Surface, border = StudyColor.Outline)
        }
    }) {
        val title = if (task.status == "missed") "Dời buổi đã bỏ lỡ" else "Dời buổi học"
        V2TopBar("Đề xuất dời lịch", title, back)
        PlanCard("Buổi cũ", taskTime(task, plan), "${task.title} · ${task.estimatedMinutes} phút", "eb3d3.svg", StudyColor.WarningTint)
        StudyText("Chọn giờ rảnh mới", size = 16, weight = FontWeight.ExtraBold)
        if (!custom) {
            val format = DateTimeFormatter.ofPattern("dd/MM · HH:mm")
            options.forEach { value ->
                val label = java.time.LocalDateTime.parse(value).format(format)
                PlanOption(label, "Trong thời gian rảnh", chosen == value) {
                    if (!state.busy) { chosen = value; model.clearFieldError(PlannerField.RESCHEDULE) }
                }
            }
        } else {
            ScheduleDateField(stringResource(R.string.schedule_new_date), LocalDate.parse(day), {
                day = it.toString(); model.clearFieldError(PlannerField.RESCHEDULE)
            }, enabled = !state.busy)
            ScheduleTimeField(stringResource(R.string.schedule_new_time), time, {
                time = it; model.clearFieldError(PlannerField.RESCHEDULE)
            }, enabled = !state.busy)
        }
        PlanStatus(state, model)
        OperationStatus(state.fieldErrors[PlannerField.RESCHEDULE], null)
    }
}

private fun availableTimes(task: PlanTask, plan: StudyPlan, tasks: List<PlanTask>): List<String> {
    val zone = ZoneId.of(plan.timezone)
    val now = ZonedDateTime.now(zone)
    val target = LocalDate.parse(plan.targetDate)
    val busy = tasks.filter { it.id != task.id && it.status == "scheduled" }.map {
        Instant.parse(it.startsAt) to Instant.parse(it.endsAt)
    }
    return buildList {
        for (offset in 0L..13L) {
            val day = now.toLocalDate().plusDays(offset)
            if (day > target) break
            for (window in plan.availability.filter { it.weekday == day.dayOfWeek.value }) {
                val start = day.atTime(LocalTime.parse(window.start))
                val instant = zone.rules.getValidOffsets(start).firstOrNull()?.let(start::toInstant) ?: continue
                val finish = instant.plusSeconds(task.estimatedMinutes * 60L)
                if (instant > now.toInstant() && minutesAt(window.start) + task.estimatedMinutes <= minutesAt(window.end)
                    && busy.none { (lo, hi) -> instant < hi && finish > lo }) add(start.toString())
                if (size >= 2) return@buildList
            }
        }
    }
}

@Composable
private fun TaskDetails(task: PlanTask, plan: StudyPlan, busy: Boolean, model: PlannerViewModel, course: Course, actions: ScreenActions,
    onReschedule: () -> Unit) {
    StudyText(task.title, size = 20)
    StudyText("${taskTime(task, plan)} · ${task.estimatedMinutes} phút · ${planStatus(task.status)}")
    if (task.status !in setOf("scheduled", "missed") || plan.status != "active") return
    val route = taskOpeningRoute(task, course)
    if (route != null) StudyButton(if (task.kind == "assessment") "Làm bài kiểm tra" else "Vào học", { actions.navigate(route) }, enabled = !busy)
    if (task.fixed) {
        StudyText(stringResource(R.string.ui_bai_kiem_tra_theo_han_nop_cua_bai_duoc_giao_nen_khong_d), size = 13, color = StudyColor.Muted)
        return
    }
    var taskAction by rememberSaveable(task.id) { mutableStateOf<Boolean?>(null) }
    StudyButton(stringResource(R.string.ui_doi_buoi_hoc), onReschedule, enabled = !busy, background = StudyColor.Surface)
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
