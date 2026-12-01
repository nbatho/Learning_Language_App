package com.example.languagelearning.feature.practice.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.audio.InterruptReason
import com.example.languagelearning.core.audio.RecorderState
import com.example.languagelearning.core.audio.RecordingLimit
import com.example.languagelearning.core.audio.StartResult
import com.example.languagelearning.core.audio.VoiceRecorder
import com.example.languagelearning.core.audio.WavFormat
import com.example.languagelearning.core.audio.recordingFile
import com.example.languagelearning.core.audio.rememberMicrophoneSettings
import com.example.languagelearning.core.ui.components.StudyButton
import com.example.languagelearning.core.ui.components.StudyPanel
import com.example.languagelearning.core.ui.components.StudyProgress
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.theme.StudyColor
import java.io.File

internal fun formatAudioClock(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000L)
    return "%02d:%02d".format(totalSeconds / 60L, totalSeconds % 60L)
}

internal fun selfPracticeRecordingName(promptId: String): String =
    "self-practice-" + promptId.replace(Regex("[^A-Za-z0-9_-]"), "_")

internal fun deleteSavedRecording(file: File): Boolean = !file.exists() || file.delete()

/**
 * Inline local recorder for Speaking self-practice: record, play/pause, delete and re-record
 * directly inside PRACTICE-09, keeping the WAV file on the device under the current user's folder.
 */
@Composable
internal fun SelfPracticeSpeakingRecorder(
    promptId: String,
    voice: VoiceRecorder?,
    userId: String?,
    locked: Boolean,
    onRecordingChange: (Boolean) -> Unit = {},
) {
    if (voice == null || userId == null) return
    val context = LocalContext.current
    val recorder by voice.recorder.state.collectAsStateWithLifecycle()
    val playback by voice.player.state.collectAsStateWithLifecycle()

    val target = remember(promptId, userId) {
        recordingFile(context, userId, selfPracticeRecordingName(promptId))
    }
    var savedDurationMs by remember(promptId, userId) {
        mutableLongStateOf(WavFormat.durationMsFromFile(target))
    }
    var reachedLimit by remember(promptId, userId) { mutableStateOf(false) }
    var notice by remember(promptId, userId) { mutableStateOf<String?>(null) }
    var statusMessage by remember(promptId, userId) { mutableStateOf<String?>(null) }
    var needsSettings by remember(promptId, userId) { mutableStateOf(false) }

    val live = recorder as? RecorderState.Recording
    LaunchedEffect(live != null) { onRecordingChange(live != null) }

    DisposableEffect(promptId, voice) {
        onDispose {
            onRecordingChange(false)
            voice.cancelPermissionRequest()
            voice.interrupt(InterruptReason.BACKGROUND)
            voice.recorder.resetToIdle()
            voice.player.release()
        }
    }

    LaunchedEffect(recorder, target) {
        val done = recorder as? RecorderState.Recorded ?: return@LaunchedEffect
        if (done.clip.file == target) {
            savedDurationMs = done.clip.durationMs
            reachedLimit = done.reachedLimit
            notice = null
            statusMessage = null
            // Keep the WAV file on disk while freeing the shared recorder for other screens.
            voice.recorder.resetToIdle()
        }
    }

    val permNeeded = stringResource(R.string.self_practice_permission_needed)
    val permDenied = stringResource(R.string.self_practice_permission_denied)
    val audioBusy = stringResource(R.string.self_practice_audio_busy)
    val playbackErr = stringResource(R.string.self_practice_playback_error)
    val deletedMsg = stringResource(R.string.self_practice_recording_deleted)

    fun startRecording() {
        if (locked) return
        statusMessage = null
        reachedLimit = false
        voice.player.release()
        fun handle(result: StartResult) {
            needsSettings = result == StartResult.PERMISSION_DENIED
            notice = when (result) {
                StartResult.STARTED, StartResult.ALREADY_RECORDING -> null
                StartResult.NEEDS_PERMISSION -> permNeeded
                StartResult.PERMISSION_DENIED -> permDenied
                StartResult.AUDIO_BUSY -> audioBusy
            }
        }
        val result = voice.start(target, RecordingLimit.SELF_PRACTICE, ::handle)
        if (result != StartResult.NEEDS_PERMISSION) handle(result)
    }

    fun togglePlayback() {
        if (live != null || !target.isFile) return
        notice = null
        statusMessage = null
        if (playback.playing) {
            voice.player.pause()
        } else {
            runCatching { voice.player.play(target) }.onFailure {
                voice.player.release()
                notice = playbackErr
            }
        }
    }

    fun deleteRecording() {
        if (live != null || locked) return
        voice.player.release()
        voice.recorder.resetToIdle()
        deleteSavedRecording(target)
        savedDurationMs = 0L
        reachedLimit = false
        notice = null
        statusMessage = deletedMsg
    }

    val openSettings = rememberMicrophoneSettings(::startRecording)
    val hasRecording = savedDurationMs > 0L && target.isFile

    StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, gap = 12) {
        when {
            live != null -> {
                StudyText(
                    text = stringResource(
                        R.string.self_practice_recording_timer,
                        formatAudioClock(live.elapsedMs),
                        formatAudioClock(live.limitMs),
                    ),
                    size = 18,
                    lineHeight = 24,
                    weight = FontWeight.ExtraBold,
                    color = StudyColor.Heading,
                )
                StudyProgress(live.level.coerceIn(0.05f, 1f))
                StudyButton(stringResource(R.string.self_practice_stop), voice::stop)
            }

            hasRecording -> {
                val totalMs = playback.durationMs.takeIf { it > 0L } ?: savedDurationMs
                val label = if (playback.playing) {
                    stringResource(
                        R.string.self_practice_playing_timer,
                        formatAudioClock(playback.positionMs),
                        formatAudioClock(totalMs),
                    )
                } else {
                    stringResource(R.string.self_practice_recorded_title, formatAudioClock(totalMs))
                }
                StudyText(label, size = 16, lineHeight = 22, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                if (totalMs > 0L) {
                    StudyProgress(if (playback.playing) playback.positionMs.toFloat() / totalMs.toFloat() else 0f)
                }
                if (reachedLimit) {
                    StudyText(
                        stringResource(R.string.self_practice_limit_reached),
                        size = 13,
                        lineHeight = 18,
                        color = StudyColor.Muted,
                    )
                }
                StudyButton(
                    label = stringResource(if (playback.playing) R.string.self_practice_pause else R.string.self_practice_play),
                    onClick = ::togglePlayback,
                    enabled = !locked,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyButton(
                        label = stringResource(R.string.self_practice_rerecord),
                        onClick = ::startRecording,
                        modifier = Modifier.weight(1f),
                        background = StudyColor.Surface,
                        border = StudyColor.Outline,
                        enabled = !locked,
                    )
                    StudyButton(
                        label = stringResource(R.string.self_practice_delete_recording),
                        onClick = ::deleteRecording,
                        modifier = Modifier.weight(1f),
                        background = StudyColor.Surface,
                        foreground = StudyColor.Error,
                        border = StudyColor.Outline,
                        enabled = !locked,
                    )
                }
            }

            else -> {
                StudyText(
                    text = stringResource(R.string.self_practice_recording_note),
                    size = 13,
                    lineHeight = 18,
                    color = StudyColor.Muted,
                )
                StudyButton(
                    label = stringResource(R.string.self_practice_record),
                    onClick = ::startRecording,
                    enabled = !locked,
                )
            }
        }

        val recorderNotice = when (val state = recorder) {
            is RecorderState.Interrupted -> stringResource(R.string.self_practice_interrupted)
            is RecorderState.Failed -> state.message
            else -> null
        }
        (notice ?: recorderNotice)?.let {
            StudyText(it, size = 13, lineHeight = 18, color = StudyColor.Error)
        }
        statusMessage?.let {
            StudyText(it, size = 13, lineHeight = 18, color = StudyColor.Muted)
        }
        if (needsSettings) {
            TextButton(openSettings, enabled = !locked) {
                Text(stringResource(R.string.open_app_settings))
            }
        }
    }
}
