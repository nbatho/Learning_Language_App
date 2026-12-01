package com.example.languagelearning.core.audio

import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Why a recording was abandoned; the screen offers to record again. */
enum class InterruptReason {
    /** A call, alarm or other app took the audio focus. */
    AUDIO_FOCUS,
    /** The app left the foreground. */
    BACKGROUND,
}

sealed interface RecorderState {
    data object Idle : RecorderState
    /** [level] is the peak of the last chunk, 0..1, for a live meter. */
    data class Recording(val elapsedMs: Long, val limitMs: Long, val level: Float) : RecorderState {
        val remainingMs: Long get() = (limitMs - elapsedMs).coerceAtLeast(0)
    }
    /** [reachedLimit]: stopped by the duration limit rather than by the learner. */
    data class Recorded(val clip: WavClip, val reachedLimit: Boolean) : RecorderState
    data class Interrupted(val reason: InterruptReason) : RecorderState
    data class Failed(val message: String) : RecorderState
}

/**
 * Records one WAV clip at a time for pronunciation and assessment answers. Audio goes to `<target>.part`
 * and becomes [target] only when it ends normally, so an interrupted or failed take never leaves a
 * half-written file behind; an interruption discards the take.
 */
class WavRecorder(
    private val openSource: () -> PcmSource,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val minDurationMs: Long = MIN_DURATION_MS,
) {
    private sealed interface Stop {
        data object Finish : Stop
        data class Interrupt(val reason: InterruptReason) : Stop
    }

    private val mutableState = MutableStateFlow<RecorderState>(RecorderState.Idle)
    val state = mutableState.asStateFlow()
    private val stop = AtomicReference<Stop?>(null)
    private var job: Job? = null

    val recording: Boolean get() = state.value is RecorderState.Recording

    /** Starts a take in [scope]; ignored while one is running. */
    fun start(scope: CoroutineScope, target: File, limit: RecordingLimit) {
        if (job?.isActive == true) return
        job = scope.launch { record(target, limit.maxDurationMs) }
    }

    /** Ends the take and keeps it. */
    fun stop() { stop.compareAndSet(null, Stop.Finish) }

    /** Ends the take and throws it away (call, audio focus loss, app in background). */
    fun interrupt(reason: InterruptReason) {
        if (recording) stop.set(Stop.Interrupt(reason))
    }

    /** Deletes a kept clip and returns to [RecorderState.Idle], e.g. before recording again. */
    fun discard() {
        if (recording) return
        (state.value as? RecorderState.Recorded)?.clip?.file?.delete()
        mutableState.value = RecorderState.Idle
    }

    /** Returns to [RecorderState.Idle] without deleting the clip file (used when the file stays on disk). */
    fun resetToIdle() {
        if (recording) return
        mutableState.value = RecorderState.Idle
    }

    /** Records until stopped, interrupted or [limitMs] is reached; returns the final state. */
    suspend fun record(target: File, limitMs: Long): RecorderState = withContext(io) {
        stop.set(null)
        val part = File(target.parentFile, target.name + ".part")
        target.parentFile?.mkdirs()
        val limitBytes = WavFormat.dataBytesFor(limitMs)
        var written = 0L
        val source = try { openSource() } catch (error: Exception) { return@withContext fail(part, error) }
        val outcome: RecorderState = try {
            FileOutputStream(part).use { out ->
                out.write(WavFormat.header(0))
                source.start()
                mutableState.value = RecorderState.Recording(0, limitMs, 0f)
                val buffer = ByteArray(CHUNK_BYTES)
                while (isActive && stop.get() == null && written < limitBytes) {
                    val count = source.read(buffer)
                    if (count < 0) throw IllegalStateException("Micro báo lỗi khi đang ghi ($count).")
                    // Never exceed the limit, and keep whole 16-bit samples.
                    val take = minOf(count.toLong(), limitBytes - written).toInt() and 1.inv()
                    out.write(buffer, 0, take)
                    written += take
                    mutableState.value = RecorderState.Recording(WavFormat.durationMs(written), limitMs, peak(buffer, take))
                }
            }
            val interrupted = stop.get() as? Stop.Interrupt
            when {
                !isActive || interrupted != null -> { part.delete(); RecorderState.Interrupted(interrupted?.reason ?: InterruptReason.BACKGROUND) }
                WavFormat.durationMs(written) < minDurationMs -> { part.delete(); RecorderState.Failed(TOO_SHORT) }
                else -> {
                    WavFormat.finalize(part, written)
                    target.delete()
                    if (!part.renameTo(target)) throw IllegalStateException("Không lưu được bản ghi.")
                    RecorderState.Recorded(WavClip(target, WavFormat.durationMs(written), target.length()), reachedLimit = written >= limitBytes)
                }
            }
        } catch (error: Exception) {
            fail(part, error)
        } finally {
            runCatching { source.stop() }
            runCatching { source.release() }
        }
        mutableState.value = outcome
        outcome
    }

    private fun fail(part: File, error: Exception): RecorderState {
        part.delete()
        return RecorderState.Failed(error.message ?: "Không ghi âm được. Hãy thử lại.").also { mutableState.value = it }
    }

    private fun peak(buffer: ByteArray, length: Int): Float {
        var max = 0
        var i = 0
        while (i + 1 < length) {
            val sample = (buffer[i].toInt() and 0xFF) or (buffer[i + 1].toInt() shl 8)
            max = maxOf(max, abs(sample.toShort().toInt()))
            i += 2
        }
        return max / 32768f
    }

    companion object {
        /** 100 ms of audio per read. */
        const val CHUNK_BYTES = WavFormat.BYTES_PER_SECOND / 10
        const val MIN_DURATION_MS = 500L
        const val TOO_SHORT = "Bản ghi quá ngắn. Hãy nói trọn câu rồi mới chạm Dừng."
    }
}
