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
    val operationError: String? = null,
    val fieldErrors: Map<PlannerField, String> = emptyMap(),
    val notice: String? = null,
    val plan: StudyPlan? = null,
    val tasks: List<PlanTask> = emptyList(),
    val from: LocalDate,
    val step: Int = 0,
    val preview: List<SuggestedPlanTask>? = null,
)

internal enum class PlannerField { MINUTES, DATE, TIMEZONE, WINDOWS, RESCHEDULE }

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

    fun editGoals() {
        if (!state.value.busy) mutable.value = state.value.copy(step = 1, fieldErrors = emptyMap(), operationError = null, notice = null)
    }
    fun editAvailability() {
        if (!state.value.busy) mutable.value = state.value.copy(step = 2, fieldErrors = emptyMap(), operationError = null, notice = null)
    }
    fun closeEditor() { if (!state.value.busy) closeSavedEditor() }

    private fun closeSavedEditor() {
        mutable.value = state.value.copy(step = 0, preview = null, fieldErrors = emptyMap(), operationError = null, notice = null)
    }
    fun clearFieldError(field: PlannerField) {
        mutable.value = state.value.copy(fieldErrors = state.value.fieldErrors - field)
    }

    fun reload(initial: Boolean = false) = run(loading = true) {
        val plan = fetchPlan()
        val from = if (initial || state.value.plan == null) plan?.let { selectedDate(it) } ?: today(timezone) else state.value.from
        publishPlan(plan, from)
    }

    fun moveWeek(weeks: Long) {
        val plan = state.value.plan ?: return
        run(loading = true) { publishPlan(plan, state.value.from.plusWeeks(weeks)) }
    }

    private fun selectedDate(plan: StudyPlan) = focusDate?.let { dateAt(it, plan.timezone).minusDays(1) } ?: today(plan.timezone)

    fun saveGoals(minutes: String, target: String, assessmentCycle: String? = null) {
        val plan = state.value.plan
        val zone = plan?.timezone ?: timezone
        val value = minutes.toIntOrNull()
        val date = runCatching { LocalDate.parse(target.trim()) }.getOrNull()
        val errors = buildMap {
            if (value == null || value !in 1..10080) put(PlannerField.MINUTES, "Nhập từ 1 đến 10.080 phút mỗi tuần.")
            if (date == null || date < today(zone) || date > today(zone).plusDays(365)) {
                put(PlannerField.DATE, "Chọn ngày mục tiêu trong 365 ngày tới.")
            }
        }
        if (errors.isNotEmpty() || value == null || date == null) {
            mutable.value = state.value.copy(fieldErrors = errors)
            return
        }
        run {
            val saved = repository.saveGoals(courseId, SaveGoalsCommand(value, date.toString(), plan?.takeUnless { it.isClosed }?.version, assessmentCycle))
            mutable.value = state.value.copy(plan = saved, step = 2)
        }
    }

    fun saveAvailability(zone: String, windows: List<ScheduleWindow>) {
        val plan = state.value.plan ?: return
        val normalizedZone = zone.trim()
        val sorted = windows.sortedWith(compareBy(ScheduleWindow::weekday, ScheduleWindow::start))
        val errors = buildMap {
            if (normalizedZone !in ZoneId.getAvailableZoneIds()) put(PlannerField.TIMEZONE, "Chọn một múi giờ trong danh sách.")
            if (sorted.size > 50 ||
                sorted.any { it.weekday !in 1..7 || !validTime(it.start) || !(validTime(it.end) || it.end == "24:00") || it.end <= it.start } ||
                sorted.zipWithNext().any { (a, b) -> a.weekday == b.weekday && a.end > b.start }) {
                put(PlannerField.WINDOWS, "Chọn tối đa 50 khung giờ hợp lệ và không chồng lên nhau.")
            }
        }
        if (errors.isNotEmpty()) {
            mutable.value = state.value.copy(fieldErrors = errors)
            return
        }
        run {
            val saved = repository.updateAvailability(courseId, UpdateAvailabilityCommand(normalizedZone, sorted, plan.version))
            mutable.value = state.value.copy(plan = saved, from = today(saved.timezone))
            if (saved.status == "paused") closeSavedEditor() else loadPreview(saved, today(saved.timezone))
        }
    }

    fun previewSchedule(allowPartial: Boolean = false) {
        val plan = state.value.plan ?: return
        val from = maxOf(state.value.from, today(plan.timezone))
        if (!canSchedule(plan, from)) return
        run { loadPreview(plan, from, allowPartial) }
    }

    fun missingMinutes(plan: StudyPlan): Int =
        (plan.weeklyMinutes - plan.availability.sumOf { window -> minutesAt(window.end) - minutesAt(window.start) }).coerceAtLeast(0)

    private suspend fun loadPreview(plan: StudyPlan, from: LocalDate, allowPartial: Boolean = false) {
        if (!canSchedule(plan, from)) return
        if (!allowPartial && missingMinutes(plan) > 0) {
            mutable.value = state.value.copy(step = 4, preview = null)
            return
        }
        val suggestion = repository.previewTasks(courseId,
            GenerateTasksCommand(from.toString(), from.plusDays(6).toString(), plan.version))
        mutable.value = state.value.copy(from = from, step = 3, preview = suggestion)
    }

    private fun canSchedule(plan: StudyPlan, from: LocalDate): Boolean {
        if (from.toString() <= plan.targetDate && plan.availability.isNotEmpty()) return true
        mutable.value = state.value.copy(operationError = "Chọn tuần trong thời hạn mục tiêu và thêm ít nhất một khung giờ rảnh.")
        return false
    }

    fun generate() {
        val plan = state.value.plan ?: return
        val from = maxOf(state.value.from, today(plan.timezone))
        if (!canSchedule(plan, from)) return
        run {
            val tasks = repository.generateTasks(courseId, GenerateTasksCommand(from.toString(), from.plusDays(6).toString(), plan.version))
            mutable.value = state.value.copy(step = 0, preview = null)
            publishPlan(fetchPlan(), from)
            val count = state.value.tasks.size
            if (tasks.isEmpty() && count == 0) mutable.value = state.value.copy(operationError = "Chưa xếp được buổi học. Hãy kiểm tra mục tiêu và giờ rảnh.")
            else mutable.value = state.value.copy(notice = "Đã xếp $count buổi học cho tuần này.")
        }
    }

    fun reschedule(task: PlanTask, start: String) {
        val plan = state.value.plan ?: return
        val zone = readZone(plan.timezone)
        val local = runCatching { LocalDateTime.parse(start.trim().replace(' ', 'T')) }.getOrNull()
        val offset = local?.let { zone.rules.getValidOffsets(it).firstOrNull() }
        val instant = if (local != null && offset != null) local.toInstant(offset) else null
        if (instant == null || !instant.isAfter(clock.instant())) {
            mutable.value = state.value.copy(fieldErrors = mapOf(PlannerField.RESCHEDULE to "Chọn ngày giờ hợp lệ trong tương lai."))
            return
        }
        run {
            repository.rescheduleTask(task.id, RescheduleTaskCommand(instant.toString(),
                instant.plusSeconds(task.estimatedMinutes * 60L).toString(), task.scheduleVersion))
            publishPlan(fetchPlan(), dateAt(instant, plan.timezone))
            mutable.value = state.value.copy(notice = "Đã dời buổi học.")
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
        val tasks = if (plan == null) emptyList() else
            repository.listTasks(courseId, from.toString(), from.plusDays(6).toString()).filter { it.planId == plan.id }
        mutable.value = state.value.copy(plan = plan, from = from, tasks = tasks)
    }

    private fun run(loading: Boolean = false, delete: Boolean = false, block: suspend () -> Unit) {
        if (state.value.busy) return
        mutable.value = state.value.copy(loading = loading, busy = true,
            error = if (loading) null else state.value.error, operationError = null, fieldErrors = emptyMap(), notice = null)
        viewModelScope.launch {
            try { block() }
            catch (error: CancellationException) { throw error }
            catch (error: Exception) {
                if (error is AppException && error.status == 409) {
                    try { publishPlan(fetchPlan(), state.value.from) }
                    catch (refresh: CancellationException) { throw refresh }
                    catch (_: Exception) { }
                }
                val message = if (delete && error is AppException && error.status == 409)
                    "Không xóa được kế hoạch có lịch sử. Bạn có thể chọn Hủy kế hoạch." else errorMessage(error)
                mutable.value = if (loading) state.value.copy(error = message) else state.value.copy(operationError = message)
            } finally { mutable.value = state.value.copy(loading = false, busy = false) }
        }
    }
}

internal val StudyPlan.isClosed get() = status in setOf("completed", "cancelled")
internal fun minutesAt(value: String): Int = value.substringBefore(':').toInt() * 60 + value.substringAfter(':').toInt()
private fun validTime(value: String) = value.matches(Regex("(?:[01][0-9]|2[0-3]):[0-5][0-9]"))
