package com.example.languagelearning.feature.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.cache.SnapshotCache
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.model.PersonalStats
import com.example.languagelearning.domain.repository.ProgressRepository
import java.time.*
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class StatsState(val from: LocalDate, val loading: Boolean = false,
    val data: PersonalStats? = null, val error: String? = null)

data class PersonalProgressState(
    val week: StatsState, val month: StatsState, val timezone: String,
)

/** Totals of the current week or month as last loaded, shown on the next launch until the backend answers. */
internal data class StatsSnapshot(val from: String, val timezone: String, val stats: PersonalStats)

class PersonalProgressViewModel(private val repository: ProgressRepository,
    private val clock: Clock = Clock.systemUTC(),
    private val snapshots: SnapshotCache? = null,
    private val io: CoroutineDispatcher = Dispatchers.IO) : ViewModel() {
    private fun today(zone: String) = LocalDate.now(clock.withZone(ZoneId.of(zone)))
    private fun initial(zone: String): PersonalProgressState {
        val date = today(zone)
        return PersonalProgressState(StatsState(date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))),
            StatsState(date.withDayOfMonth(1)), zone)
    }
    private val mutableState = MutableStateFlow(initial("Asia/Ho_Chi_Minh"))
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var generation = 0
    private var weekJob: Job? = null
    private var monthJob: Job? = null

    fun initialize(id: String?, timezone: String) {
        val zone = runCatching { ZoneId.of(timezone).id }.getOrDefault("Asia/Ho_Chi_Minh")
        if (userId == id && state.value.timezone == zone) return
        generation++
        weekJob?.cancel(); monthJob?.cancel()
        userId = id
        mutableState.value = initial(zone)
    }

    fun load(monthly: Boolean = false, current: Boolean = false) {
        if (userId == null) return
        val value = state.value
        val period = if (monthly) value.month else value.week
        val from = if (current) {
            val date = today(value.timezone)
            if (monthly) date.withDayOfMonth(1) else date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        } else period.from
        fetch(monthly, from)
    }

    fun move(monthly: Boolean, offset: Long) {
        val period = if (monthly) state.value.month else state.value.week
        val date = if (monthly) period.from.plusMonths(offset) else period.from.plusWeeks(offset)
        if (date > today(state.value.timezone)) return
        fetch(monthly, date)
    }

    private fun currentStart(monthly: Boolean, zone: String): LocalDate = today(zone).let { date ->
        if (monthly) date.withDayOfMonth(1) else date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }

    private fun update(monthly: Boolean, value: StatsState) {
        mutableState.value = if (monthly) state.value.copy(month = value) else state.value.copy(week = value)
    }

    private fun fetch(monthly: Boolean, from: LocalDate) {
        if (userId == null) return
        if (monthly) monthJob?.cancel() else weekJob?.cancel()
        val owner = generation
        val zone = state.value.timezone
        // Refreshing the period on screen keeps its numbers visible instead of blanking them.
        val previous = (if (monthly) state.value.month else state.value.week).takeIf { it.from == from }?.data
        update(monthly, StatsState(from, loading = true, data = previous))
        val account = userId
        // Only the running week or month is saved: past periods are opened on purpose and rarely.
        val name = if (from == currentStart(monthly, zone)) if (monthly) "progress.month" else "progress.week" else null
        val job = viewModelScope.launch {
            if (previous == null && account != null && name != null) snapshots
                ?.let { cache -> withContext(io) { cache.read(account, name, StatsSnapshot::class.java) } }
                ?.takeIf { it.from == from.toString() && it.timezone == zone && generation == owner }
                ?.let { saved ->
                    val shown = if (monthly) state.value.month else state.value.week
                    if (shown.from == from && shown.data == null) update(monthly, shown.copy(data = saved.stats))
                }
            val fallback = (if (monthly) state.value.month else state.value.week).takeIf { it.from == from }?.data
            try {
                val stats = repository.detailedStats(monthly, from.toString(), zone)
                ensureActive()
                if (generation == owner) {
                    update(monthly, StatsState(from, data = stats))
                    if (account != null && name != null) snapshots?.let { cache ->
                        withContext(io) { cache.write(account, name, StatsSnapshot(from.toString(), zone, stats)) }
                    }
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                if (generation == owner) update(monthly, StatsState(from, data = fallback, error = errorMessage(error)))
            }
        }
        if (monthly) monthJob = job else weekJob = job
    }
}
