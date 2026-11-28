package com.example.languagelearning.feature.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.error.errorKind
import com.example.languagelearning.domain.model.PracticePrompt
import com.example.languagelearning.domain.model.RecordSelfPracticeCommand
import com.example.languagelearning.domain.model.SelfPracticeSkill
import com.example.languagelearning.domain.repository.PracticeRepository
import com.example.languagelearning.domain.request.ClientRequestIds
import java.time.Instant
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Prompts of one skill for one course, loaded page by page. */
data class PromptList(
    val prompts: List<PracticePrompt> = emptyList(), val nextCursor: String? = null,
    val loaded: Boolean = false, val loading: Boolean = false, val error: String? = null,
) {
    val canLoadMore: Boolean get() = loaded && nextCursor != null && !loading
}

data class SelfPracticeUiState(
    val courseId: String? = null,
    val skill: SelfPracticeSkill = SelfPracticeSkill.WRITING,
    val lists: Map<SelfPracticeSkill, PromptList> = emptyMap(),
    val current: PracticePrompt? = null,
    /** Writing only; kept in memory on this device and never sent to the backend. */
    val draft: String = "",
    val saving: Boolean = false, val error: String? = null,
    /** The completion of [current] was recorded; cleared when another prompt is opened. */
    val saved: Boolean = false,
) {
    val list: PromptList get() = lists[skill] ?: PromptList()
}

/**
 * Writing/Speaking self-practice. Only the fact of practising is recorded (POST /practice/self-practice);
 * the text and any recording stay on the device.
 */
class SelfPracticeViewModel(
    private val practice: PracticeRepository,
    private val requestIds: ClientRequestIds,
    private val nowMillis: () -> Long = System::currentTimeMillis,
) : ViewModel() {
    private val mutableState = MutableStateFlow(SelfPracticeUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var startedAt: Long? = null
    /** Frozen on the first completion attempt so a retry sends the same payload and clientRequestId. */
    private var pending: RecordSelfPracticeCommand? = null
    private val loads = mutableMapOf<SelfPracticeSkill, Job>()
    private var saveJob: Job? = null
    private val writingDrafts = mutableMapOf<Pair<String, String>, String>()

    fun initialize(id: String?, courseId: String?) {
        if (userId == id && state.value.courseId == courseId) return
        if (userId != id) writingDrafts.clear()
        loads.values.forEach { it.cancel() }; loads.clear(); saveJob?.cancel()
        userId = id; startedAt = null; pending = null
        mutableState.value = SelfPracticeUiState(courseId = courseId, skill = state.value.skill)
    }

    fun selectSkill(skill: SelfPracticeSkill) {
        mutableState.value = state.value.copy(skill = skill, error = null)
        if (!state.value.list.loaded) load(skill)
    }

    /** Loads the first page, or the next one with [more]. */
    fun load(skill: SelfPracticeSkill = state.value.skill, more: Boolean = false) {
        val courseId = state.value.courseId ?: return
        val list = state.value.lists[skill] ?: PromptList()
        if (list.loading || (more && list.nextCursor == null)) return
        val cursor = if (more) list.nextCursor else null
        update(skill) { it.copy(loading = true, error = null) }
        loads[skill] = viewModelScope.launch {
            try {
                val page = if (skill == SelfPracticeSkill.WRITING) practice.listWritingPrompts(courseId, PAGE_SIZE, cursor)
                    else practice.listSpeakingPrompts(courseId, PAGE_SIZE, cursor)
                update(skill) { current ->
                    val known = if (more) current.prompts else emptyList()
                    // A cursor that repeats a prompt is a broken page; keep the first copy.
                    PromptList(known + page.prompts.filter { prompt -> known.none { it.id == prompt.id } }, page.nextCursor, loaded = true)
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                update(skill) { it.copy(loading = false, error = errorMessage(error)) }
            }
        }
    }

    /** Opens a prompt; its practice time starts now. */
    fun open(prompt: PracticePrompt) {
        if (state.value.saving) return
        startedAt = nowMillis(); pending = null
        val course = state.value.courseId
        mutableState.value = state.value.copy(current = prompt,
            draft = writingDrafts[course to prompt.id].orEmpty(), saved = false, error = null)
    }

    fun draft(value: String) {
        val current = state.value
        val course = current.courseId ?: return
        val prompt = current.current ?: return
        writingDrafts[course to prompt.id] = value
        mutableState.value = current.copy(draft = value)
    }

    fun close() {
        if (state.value.saving) return
        startedAt = null; pending = null
        mutableState.value = state.value.copy(current = null, draft = "", saved = false, error = null)
    }

    /** Records the completion; safe to call again after a failure, it replays the same request. */
    fun complete() {
        val s = state.value
        val prompt = s.current ?: return
        if (s.saving || s.saved) return
        val command = pending ?: run {
            val start = startedAt ?: return
            val now = nowMillis()
            RecordSelfPracticeCommand(
                promptId = prompt.id, skill = prompt.skill,
                // Whole seconds: the backend compares the replayed payload exactly.
                practicedAt = Instant.ofEpochMilli(now).truncatedTo(ChronoUnit.SECONDS).toString(),
                durationSeconds = ((now - start).coerceAtLeast(0) / 1000).coerceAtMost(MAX_SECONDS).toInt(),
                clientRequestId = "",
            ).also { pending = it }
        }
        mutableState.value = s.copy(saving = true, error = null)
        saveJob = viewModelScope.launch {
            try {
                requestIds.run("practice.self:${command.promptId}", command) { id -> practice.recordSelfPractice(command.copy(clientRequestId = id)) }
                pending = null
                writingDrafts.remove(s.courseId to prompt.id)
                mutableState.value = state.value.copy(saving = false, saved = true, draft = "")
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                // A definitive rejection will not succeed on replay; the next attempt measures again.
                if (!error.errorKind.retryable) pending = null
                mutableState.value = state.value.copy(saving = false, error = errorMessage(error))
            }
        }
    }

    private fun update(skill: SelfPracticeSkill, change: (PromptList) -> PromptList) {
        val lists = state.value.lists
        mutableState.value = state.value.copy(lists = lists + (skill to change(lists[skill] ?: PromptList())))
    }

    companion object {
        const val PAGE_SIZE = 20
        private const val MAX_SECONDS = 86_400L
    }
}
