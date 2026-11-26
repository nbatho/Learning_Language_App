package com.example.languagelearning.feature.practice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.error.errorKind
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.GameRepository
import com.example.languagelearning.domain.request.ClientRequestIds
import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive

data class GameUiState(
    val courseId: String? = null,
    val session: GameSession? = null,
    val starting: Boolean = false,
    val answering: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val notEnough: Boolean = false,
    val sessionGone: Boolean = false,
    val lastResult: SubmitAnswerResult? = null,
    val unsent: Pair<String, String>? = null,
    val pendingMode: GameMode? = null,
    val needsRefresh: Boolean = false,
) {
    val busy: Boolean get() = starting || answering || loading
    val currentQuestion: GameQuestion? get() = session?.questions?.firstOrNull { it.answer == null }
}

/** The server owns answers, score and deadline. Restore only IDs and uncertain writes locally. */
class GameViewModel(
    private val games: GameRepository,
    private val requestIds: ClientRequestIds,
    private val nowMillis: () -> Long = System::currentTimeMillis,
    private val saved: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {
    private val mutableState = MutableStateFlow(GameUiState())
    val state = mutableState.asStateFlow()
    private var userId: String? = null
    private var initialized = false
    private var job: Job? = null
    private var expiryChecked: String? = null
    private var startCommand: StartSessionCommand? = null
    private var answerCommand: SubmitGameAnswerCommand? = null
    private var sessionId: String? = null

    fun initialize(user: String?, courseId: String?) {
        if (initialized && userId == user && state.value.courseId == courseId) return
        job?.cancel()
        val restore = !initialized && user != null && saved.get<String>("user") == user && saved.get<String>("course") == courseId
        initialized = true
        userId = user
        expiryChecked = null
        sessionId = if (restore) saved["session"] else null
        startCommand = if (restore) saved.get<ArrayList<String>>("start")?.let { StartSessionCommand(courseId!!, it[0], it[1]) } else null
        answerCommand = if (restore) saved.get<ArrayList<String>>("answer")?.let { SubmitGameAnswerCommand(it[0], it[1], it[2]) } else null
        saved["user"] = user
        saved["course"] = courseId
        persist()
        mutableState.value = GameUiState(courseId = courseId,
            pendingMode = startCommand?.let { command -> GameMode.entries.first { it.code == command.mode } },
            unsent = answerCommand?.let { it.questionId to it.selectedId })
        if (sessionId != null) refresh()
    }

    fun remainingMillis(): Long = state.value.session?.takeIf { it.open }
        ?.let { (Instant.parse(it.expiresAt).toEpochMilli() - nowMillis()).coerceAtLeast(0) } ?: 0

    fun start(mode: GameMode) {
        val s = state.value
        val course = s.courseId ?: return
        if (userId == null || s.busy || s.needsRefresh || s.unsent != null || s.session?.open == true) return
        if (startCommand != null && startCommand?.mode != mode.code) return
        val command = startCommand ?: StartSessionCommand(course, mode.code,
            requestIds.idFor("games.start:$userId:$course", mode)).also { startCommand = it; persist() }
        mutableState.value = s.copy(starting = true, error = null, notEnough = false, sessionGone = false, lastResult = null, pendingMode = mode)
        job = viewModelScope.launch {
            try { accept(games.startSession(command)); clearStart() }
            catch (error: Exception) {
                if (error is CancellationException) throw error
                if (!error.errorKind.retryable) clearStart()
                mutableState.value = state.value.copy(notEnough = error.errorKind == ErrorKind.CONFLICT,
                    error = errorMessage(error).takeUnless { error.errorKind == ErrorKind.CONFLICT })
            } finally { if (isActive) mutableState.value = state.value.copy(starting = false) }
        }
    }

    fun answer(questionId: String, selectedId: String) {
        val s = state.value
        val session = s.session ?: return
        val question = session.questions.firstOrNull { it.id == questionId } ?: return
        if (s.busy || s.needsRefresh || !session.open || remainingMillis() == 0L || question.answer != null || question.options.none { it.id == selectedId }) return
        if (answerCommand != null && (answerCommand?.questionId != questionId || answerCommand?.selectedId != selectedId)) return
        val command = answerCommand ?: SubmitGameAnswerCommand(questionId, selectedId,
            requestIds.idFor("games.answer:${session.id}:$questionId", selectedId)).also { answerCommand = it; persist() }
        mutableState.value = s.copy(answering = true, error = null)
        job = viewModelScope.launch {
            try {
                val result = games.submitAnswer(session.id, command)
                clearAnswer()
                mutableState.value = state.value.copy(session = session.copy(score = result.score, questions = session.questions.map {
                    if (it.id == questionId) it.copy(answer = GameAnswer(selectedId, result.correct)) else it
                }), lastResult = result)
                if (result.remainingQuestions == 0) { mutableState.value = state.value.copy(needsRefresh = true); readSession() }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                when (error.errorKind) {
                    ErrorKind.CONFLICT -> { clearAnswer(); mutableState.value = state.value.copy(needsRefresh = true); readSession() }
                    ErrorKind.NOT_FOUND -> gone()
                    else -> {
                        if (!error.errorKind.retryable) clearAnswer()
                        mutableState.value = state.value.copy(error = errorMessage(error), unsent = answerCommand?.let { it.questionId to it.selectedId })
                    }
                }
            } finally { if (isActive) mutableState.value = state.value.copy(answering = false) }
        }
    }

    fun retryAnswer() { state.value.unsent?.let { (question, option) -> answer(question, option) } }

    fun finish() {
        val session = state.value.session ?: return
        if (!session.open || state.value.busy || state.value.unsent != null || state.value.needsRefresh) return
        mutableState.value = state.value.copy(loading = true, error = null)
        job = viewModelScope.launch {
            try { accept(games.finishSession(session.id)) }
            catch (error: Exception) { handleReadError(error) }
            finally { if (isActive) mutableState.value = state.value.copy(loading = false) }
        }
    }

    /** Reload on entry/foreground return, including after task/process restoration. */
    fun refresh() {
        if (sessionId == null || state.value.busy) return
        mutableState.value = state.value.copy(loading = true, error = null, needsRefresh = true)
        job = viewModelScope.launch {
            try { readSession() }
            finally { if (isActive) mutableState.value = state.value.copy(loading = false) }
        }
    }

    fun tick() {
        val session = state.value.session ?: return
        if (session.open && remainingMillis() == 0L && expiryChecked != session.id && !state.value.busy) {
            expiryChecked = session.id
            refresh()
        }
    }

    fun reset() {
        if (state.value.busy || state.value.session?.open == true || startCommand != null) return
        sessionId = null
        clearAnswer()
        expiryChecked = null
        persist()
        mutableState.value = GameUiState(courseId = state.value.courseId)
    }

    private suspend fun readSession() {
        try { sessionId?.let { accept(games.getSession(it)) } }
        catch (error: Exception) { handleReadError(error) }
    }

    private fun handleReadError(error: Exception) {
        if (error is CancellationException) throw error
        if (error.errorKind in setOf(ErrorKind.NOT_FOUND, ErrorKind.CONFLICT)) gone()
        else mutableState.value = state.value.copy(error = errorMessage(error), needsRefresh = true)
    }

    private fun accept(session: GameSession) {
        sessionId = session.id
        val pending = answerCommand
        if (!session.open || pending != null && session.questions.any { it.id == pending.questionId && it.answer != null }) clearAnswer()
        persist()
        mutableState.value = state.value.copy(session = session, error = null, needsRefresh = false,
            unsent = answerCommand?.let { it.questionId to it.selectedId })
    }

    private fun gone() {
        sessionId = null
        clearAnswer()
        persist()
        mutableState.value = state.value.copy(session = null, sessionGone = true, needsRefresh = false, error = null)
    }

    private fun clearStart() {
        requestIds.release("games.start:$userId:${state.value.courseId}")
        startCommand = null
        persist()
        mutableState.value = state.value.copy(pendingMode = null)
    }

    private fun clearAnswer() {
        answerCommand?.let { requestIds.release("games.answer:$sessionId:${it.questionId}") }
        answerCommand = null
        persist()
        mutableState.value = state.value.copy(unsent = null)
    }

    private fun persist() {
        saved["session"] = sessionId
        saved["start"] = startCommand?.let { arrayListOf(it.mode, it.clientRequestId) }
        saved["answer"] = answerCommand?.let { arrayListOf(it.questionId, it.selectedId, it.clientRequestId) }
    }
}
