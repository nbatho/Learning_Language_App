package com.example.languagelearning.feature.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PlannerRepository
import java.time.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class PlannerState(
    val loading: Boolean = true,
    val busy: Boolean = false,
    val error: String? = null,
    val plan: StudyPlan? = null,
    val tasks: List<PlanTask> = emptyList(),
    val from: LocalDate,
    val step: Int = 0,
)

internal class PlannerViewModel(
    private val repository: PlannerRepository,
    private val courseId: String,
    val timezone: String,
    private val focusDate: Instant?,
    private val clock: Clock = Clock.systemUTC(),
) : ViewModel() {
    private val mutable = MutableStateFlow(PlannerState(from = today(timezone)))
    val state = mutable.asStateFlow()

    init { reload(initial = true) }

    private fun readZone(zone: String) = runCatching { ZoneId.of(zone) }.getOrElse { clock.zone }
    private fun today(zone: String) = LocalDate.now(clock.withZone(readZone(zone)))
    private fun dateAt(time: Instant, zone: String) = time.atZone(readZone(zone)).toLocalDate()

    fun editGoals() { mutable.value = state.value.copy(step = 1, error = null) }
    fun editAvailability() { mutable.value = state.value.copy(step = 2, error = null) }
    fun closeEditor() { mutable.value = state.value.copy(step = 0, error = null) }

    fun reload(initial: Boolean = false) = run(loading = true) {
        val plan = fetchPlan()
        val from = if (initial || state.value.plan == null) plan?.let { selectedDate(it) } ?: today(timezone) else state.value.from
        publishPlan(plan, from)
    }

    fun moveWeek(weeks: Long) {
        val plan = state.value.plan ?: return
        run { publishPlan(plan, state.value.from.plusWeeks(weeks)) }
    }

    private fun selectedDate(plan: StudyPlan) = focusDate?.let { dateAt(it, plan.timezone).minusDays(1) } ?: today(plan.timezone)

    fun saveGoals(minutes: String, target: String) {
        val plan = state.value.plan
        val zone = plan?.timezone ?: timezone
        val value = minutes.toIntOrNull()
        val date = runCatching { LocalDate.parse(target.trim()) }.getOrNull()
        if (value == null || value !in 1..10080 || date == null || date < today(zone) || date > today(zone).plusDays(365)) {
            fail("Nhập 1–10080 phút mỗi tuần và ngày mục tiêu trong 365 ngày tới (YYYY-MM-DD).")
            return
        }
        run {
            val saved = repository.saveGoals(courseId, SaveGoalsCommand(value, date.toString(), plan?.takeUnless { it.isClosed }?.version))
            mutable.value = state.value.copy(plan = saved, step = 2)
        }
    }

    fun saveAvailability(zone: String, windows: List<ScheduleWindow>) {
        val plan = state.value.plan ?: return
        val normalizedZone = zone.trim()
        val sorted = windows.sortedWith(compareBy(ScheduleWindow::weekday, ScheduleWindow::start))
        if (normalizedZone !in ZoneId.getAvailableZoneIds() || sorted.size > 50 ||
            sorted.any { it.weekday !in 1..7 || !validTime(it.start) || !(validTime(it.end) || it.end == "24:00") || it.end <= it.start } ||
            sorted.zipWithNext().any { (a, b) -> a.weekday == b.weekday && a.end > b.start }) {
            fail("Chọn múi giờ IANA và tối đa 50 khung giờ hợp lệ, không trùng nhau.")
            return
        }
        run {
            val saved = repository.updateAvailability(courseId, UpdateAvailabilityCommand(normalizedZone, sorted, plan.version))
            mutable.value = state.value.copy(plan = saved, from = today(saved.timezone), step = 3)
        }
    }

    fun generate() {
        val plan = state.value.plan ?: return
        val from = maxOf(state.value.from, today(plan.timezone))
        if (from.toString() > plan.targetDate || plan.availability.isEmpty()) {
            fail("Chọn tuần trong thời hạn mục tiêu và thêm ít nhất một khung giờ rảnh.")
            return
        }
        run {
            val tasks = repository.generateTasks(courseId, GenerateTasksCommand(from.toString(), from.plusDays(6).toString(), plan.version))
            mutable.value = state.value.copy(step = 0)
            publishPlan(fetchPlan(), from)
            if (tasks.isEmpty() && state.value.tasks.isEmpty()) fail("Chưa xếp được buổi học. Hãy kiểm tra mục tiêu và giờ rảnh.")
        }
    }

    fun reschedule(task: PlanTask, start: String) {
        val plan = state.value.plan ?: return
        val zone = ZoneId.of(plan.timezone)
        val local = runCatching { LocalDateTime.parse(start.trim().replace(' ', 'T')) }.getOrNull()
        val offset = local?.let { zone.rules.getValidOffsets(it).firstOrNull() }
        val instant = if (local != null && offset != null) local.toInstant(offset) else null
        if (instant == null || !instant.isAfter(clock.instant())) {
            fail("Nhập ngày giờ trong tương lai theo dạng YYYY-MM-DD HH:mm.")
            return
        }
        run {
            repository.rescheduleTask(task.id, RescheduleTaskCommand(instant.toString(),
                instant.plusSeconds(task.estimatedMinutes * 60L).toString(), task.scheduleVersion))
            publishPlan(fetchPlan(), dateAt(instant, plan.timezone))
        }
    }

    fun changeTask(task: PlanTask, cancel: Boolean) = run {
        if (cancel) repository.cancelTask(task.id, task.scheduleVersion) else repository.skipTask(task.id, task.scheduleVersion)
        publishPlan(fetchPlan(), state.value.from)
    }

    fun togglePause(plan: StudyPlan) = run {
        val updated = if (plan.status == "paused") repository.resumePlan(courseId) else repository.pausePlan(courseId)
        publishPlan(updated, state.value.from)
    }

    fun closePlan(plan: StudyPlan, action: String) = run(delete = action == "delete") {
        val updated = when (action) {
            "cancel" -> repository.cancelPlan(courseId, plan.id, plan.version)
            "complete" -> repository.completePlan(courseId, plan.id, plan.version)
            else -> { repository.deletePlan(courseId, plan.id, plan.version); fetchPlan() }
        }
        publishPlan(updated, state.value.from)
    }

    private suspend fun fetchPlan(): StudyPlan? = try {
        repository.getPlan(courseId)
    } catch (error: AppException) {
        if (error.status == 404) null else throw error
    }

    private suspend fun publishPlan(plan: StudyPlan?, from: LocalDate) {
        mutable.value = state.value.copy(plan = plan, from = from, tasks = emptyList())
        if (plan != null) {
            val tasks = repository.listTasks(courseId, from.toString(), from.plusDays(6).toString())
            mutable.value = state.value.copy(tasks = tasks.filter { it.planId == plan.id })
        }
    }

    private fun fail(message: String) { mutable.value = state.value.copy(error = message) }

    private fun run(loading: Boolean = false, delete: Boolean = false, block: suspend () -> Unit) {
        if (state.value.busy) return
        mutable.value = state.value.copy(loading = loading, busy = true, error = null)
        viewModelScope.launch {
            try { block() }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                if (error is AppException && error.status == 409) {
                    try { publishPlan(fetchPlan(), state.value.from) }
                    catch (refresh: CancellationException) { throw refresh }
                    catch (_: Exception) { }
                }
                fail(if (delete && error is AppException && error.status == 409)
                    "Không xóa được kế hoạch có lịch sử. Bạn có thể chọn Hủy kế hoạch." else errorMessage(error))
            } finally { mutable.value = state.value.copy(loading = false, busy = false) }
        }
    }
}

internal val StudyPlan.isClosed get() = status in setOf("completed", "cancelled")
private fun validTime(value: String) = value.matches(Regex("(?:[01][0-9]|2[0-3]):[0-5][0-9]"))
