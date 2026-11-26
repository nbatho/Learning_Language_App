package com.example.languagelearning.feature.progress

import com.example.languagelearning.domain.error.ErrorKind
import com.example.languagelearning.domain.error.errorKind
import com.example.languagelearning.domain.model.HeartbeatStudySessionCommand
import com.example.languagelearning.domain.model.StartStudySessionCommand
import com.example.languagelearning.domain.model.StudyResourceKind
import com.example.languagelearning.domain.model.StudySession
import com.example.languagelearning.domain.repository.ProgressRepository
import com.example.languagelearning.domain.request.ClientRequestIds
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** A course and what the learner does in it; one backend study session covers one activity. */
data class StudyActivity(val courseId: String, val kind: StudyResourceKind)

/**
 * Turns "this activity is on screen" and "the app is in the foreground" into backend study sessions,
 * so no ViewModel repeats it:
 *
 * - [enter] opens a session (POST /progress/study-sessions) and [leave] closes it; entering another
 *   activity closes the previous one first.
 * - While in the foreground it sends a heartbeat every [heartbeatMillis] (≤ 60 s) crediting only
 *   foreground seconds, at most 120 per heartbeat. [background] flushes and stops the heartbeats.
 * - /end does not credit time since the last heartbeat, so leaving sends a final heartbeat first.
 * - The backend ends a session after 120 s without heartbeats (the heartbeat then reports "ended",
 *   later ones get 409); the next heartbeat or return to the foreground opens a new session.
 *
 * Commands run one at a time in call order on the tracker's own scope, which outlives screens so
 * the closing requests still go out after a screen is gone.
 */
class StudySessionTracker(
    private val progress: ProgressRepository,
    private val requestIds: ClientRequestIds = ClientRequestIds(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
    private val nowMillis: () -> Long = { System.nanoTime() / 1_000_000 },
    private val heartbeatMillis: Long = HEARTBEAT_INTERVAL_MILLIS,
) {
    private sealed interface Command {
        data class Enter(val activity: StudyActivity) : Command
        data object Leave : Command
        data class Foreground(val visible: Boolean) : Command
        data object Tick : Command
        data object Reset : Command
    }

    /** Open backend session, for diagnostics and tests. */
    private val mutableSession = MutableStateFlow<StudySession?>(null)
    val session = mutableSession.asStateFlow()

    private val commands = Channel<Command>(Channel.UNLIMITED)
    private var activity: StudyActivity? = null
    private var foreground = false
    /** Start of the foreground stretch not yet added to [pendingMillis]. */
    private var countingSince: Long? = null
    /** Foreground time not yet credited by a heartbeat. */
    private var pendingMillis = 0L
    /** The backend refused this activity (not enrolled, unknown course, signed out): stop trying. */
    private var refused = false
    private var ticker: Job? = null

    init {
        scope.launch {
            for (command in commands) {
                try { handle(command) } catch (error: Exception) {
                    if (error is CancellationException) throw error
                    // A tracking failure must never surface in the learning flow.
                }
            }
        }
    }

    fun enter(activity: StudyActivity) { commands.trySend(Command.Enter(activity)) }
    fun leave() { commands.trySend(Command.Leave) }
    fun foreground() { commands.trySend(Command.Foreground(true)) }
    fun background() { commands.trySend(Command.Foreground(false)) }
    /** Forgets the session without requests, e.g. after sign-out when the token is gone. */
    fun reset() { commands.trySend(Command.Reset) }

    private suspend fun handle(command: Command) {
        when (command) {
            is Command.Enter -> if (command.activity != activity) {
                finish()
                activity = command.activity
                refused = false
                if (foreground) { countingSince = nowMillis(); ensureSession() }
            }
            Command.Leave -> { finish(); activity = null }
            is Command.Foreground -> if (command.visible != foreground) {
                if (command.visible) {
                    foreground = true
                    countingSince = nowMillis()
                    // Touch the session at once: it keeps it open, or reveals it was ended while away.
                    if (mutableSession.value != null) heartbeat(restart = true) else ensureSession()
                } else {
                    collect()
                    foreground = false
                    countingSince = null
                    heartbeat(restart = false)
                }
            }
            Command.Tick -> if (foreground && activity != null) {
                collect()
                if (mutableSession.value != null) heartbeat(restart = true) else ensureSession()
            }
            Command.Reset -> {
                activity = null; mutableSession.value = null; refused = false
                pendingMillis = 0; countingSince = if (foreground) nowMillis() else null
                requestIds.release(START_KEY)
            }
        }
        updateTicker()
    }

    private fun updateTicker() {
        val running = foreground && activity != null && !refused
        if (running && ticker?.isActive != true) {
            ticker = scope.launch {
                while (isActive) { delay(heartbeatMillis); commands.send(Command.Tick) }
            }
        } else if (!running) {
            ticker?.cancel(); ticker = null
        }
    }

    private fun collect() {
        val since = countingSince ?: return
        val now = nowMillis()
        // Unsent seconds beyond one heartbeat's limit could never be credited.
        pendingMillis = (pendingMillis + (now - since).coerceAtLeast(0)).coerceAtMost(MAX_HEARTBEAT_SECONDS * 1000L)
        countingSince = now
    }

    private suspend fun ensureSession() {
        val target = activity ?: return
        if (refused || mutableSession.value != null) return
        try {
            mutableSession.value = requestIds.run(START_KEY, target) { id ->
                progress.startStudySession(StartStudySessionCommand(target.courseId, target.kind.code, id))
            }
            // Time before the session existed cannot be credited to it.
            pendingMillis = 0
            if (foreground) countingSince = nowMillis()
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            if (!error.errorKind.retryable) refused = true
        }
    }

    /** Sends the pending seconds. With [restart], a session the backend has closed is replaced. */
    private suspend fun heartbeat(restart: Boolean) {
        val current = mutableSession.value ?: return
        val seconds = (pendingMillis / 1000).toInt()
        try {
            val updated = progress.heartbeatStudySession(current.id, HeartbeatStudySessionCommand(seconds))
            pendingMillis -= seconds * 1000L
            if (updated.ended) replaceEnded(restart) else mutableSession.value = updated
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            when (error.errorKind) {
                ErrorKind.CONFLICT, ErrorKind.NOT_FOUND -> replaceEnded(restart)
                ErrorKind.UNAUTHORIZED, ErrorKind.FORBIDDEN -> { mutableSession.value = null; refused = true }
                else -> Unit // Keep the seconds and try again on the next tick.
            }
        }
    }

    private suspend fun replaceEnded(restart: Boolean) {
        // The backend closed it at its last heartbeat; the seconds after that are lost.
        mutableSession.value = null
        pendingMillis = 0
        if (restart && foreground) ensureSession()
    }

    private suspend fun finish() {
        val current = mutableSession.value
        if (current == null) {
            requestIds.release(START_KEY)
            pendingMillis = 0
            return
        }
        collect()
        heartbeat(restart = false)
        mutableSession.value?.let { open ->
            try { progress.endStudySession(open.id) } catch (error: Exception) {
                if (error is CancellationException) throw error
                // The backend closes it after 120 s without heartbeats anyway.
            }
        }
        mutableSession.value = null
        pendingMillis = 0
    }

    companion object {
        const val HEARTBEAT_INTERVAL_MILLIS = 30_000L
        const val MAX_HEARTBEAT_SECONDS = 120
        private const val START_KEY = "progress.study-session.start"
    }
}
