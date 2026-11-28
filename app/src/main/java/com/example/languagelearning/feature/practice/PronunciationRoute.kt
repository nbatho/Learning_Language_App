package com.example.languagelearning.feature.practice

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.audio.*
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.PronunciationAttempt
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

val pronunciationRoutes = setOf(PracticeRoutes.Pronunciation, PracticeRoutes.PronunciationResult, PracticeRoutes.AnalysisError)
val recordingRoutes = setOf(PracticeRoutes.RecordingRecording, PracticeRoutes.RecordingPreview,
    PracticeRoutes.MicrophonePermission, PracticeRoutes.RecordingInterrupted)

private fun clock(ms: Long) = "%02d:%02d".format(ms / 60_000, ms / 1000 % 60)

/**
 * Pronunciation (PRACTICE-04 → 05 → 06 → 15, or 16/14/13) bound to the backend: the sentence and its
 * sample from GET /pronunciation/tasks, a real WAV take, background upload, and the grade from polling.
 */
@Composable
fun PronunciationRoute(route: String, actions: ScreenActions, viewModel: PronunciationViewModel,
    voice: VoiceRecorder, userId: String?, requestedTaskId: String? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val recorder by voice.recorder.state.collectAsStateWithLifecycle()
    val playback by voice.player.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var notice by remember { mutableStateOf<String?>(null) }
    val task = state.task.takeIf { route != PracticeRoutes.Pronunciation || requestedTaskId == null || it?.id == requestedTaskId }
    LaunchedEffect(viewModel, route, requestedTaskId, userId) {
        if (route == PracticeRoutes.Pronunciation) viewModel.open(requestedTaskId)
    }
    val clip = (recorder as? RecorderState.Recorded)?.clip
    DisposableEffect(route, voice) {
        onDispose { voice.cancelPermissionRequest() }
    }

    fun startRecording(replace: Boolean) {
        val owner = userId ?: return
        if (task == null || state.loading) return
        voice.discard()
        fun handle(result: StartResult) = when (result) {
            StartResult.STARTED, StartResult.ALREADY_RECORDING -> { notice = null; if (replace) actions.replace(PracticeRoutes.RecordingRecording) else actions.navigate(PracticeRoutes.RecordingRecording) }
            StartResult.NEEDS_PERMISSION -> { notice = "Cần quyền micro để ghi âm. Hãy cho phép khi ứng dụng hỏi lại." }
            StartResult.PERMISSION_DENIED -> actions.navigate(PracticeRoutes.MicrophonePermission)
            StartResult.AUDIO_BUSY -> notice = "Micro đang bận (có thể do cuộc gọi). Hãy thử lại sau."
        }
        val result = voice.start(recordingFile(context, owner, "pronunciation"), RecordingLimit.PRONUNCIATION, ::handle)
        if (result != StartResult.NEEDS_PERMISSION) handle(result)
    }
    fun send() {
        val take = clip ?: return
        voice.player.release()
        viewModel.submit(take.file.path, take.durationMs)
        actions.replace(PracticeRoutes.PronunciationResult)
    }

    when (route) {
        PracticeRoutes.Pronunciation -> {
            StudyScreen(footer = task?.let {
                { StudyButton(stringResource(R.string.pronunciation_record), { startRecording(replace = false) }, enabled = !state.loading) }
            }) {
                V2TopBar(stringResource(R.string.pronunciation_context), stringResource(R.string.pronunciation_title), actions.back)
                RequestStatus(state.loading || (requestedTaskId != null && task == null && state.error == null),
                    state.error, stringResource(R.string.remote_retry), { viewModel.open(requestedTaskId) })
                if (state.empty && requestedTaskId == null) StudyText(stringResource(R.string.pronunciation_empty))
                OperationStatus(notice, null)
                task?.let { selected ->
                    StudyText("${state.index + 1} / ${state.tasks.size}", color = StudyColor.Muted)
                    StudyText(selected.referenceText, size = 34, lineHeight = 44)
                    StudyButton(stringResource(if (playback.playing) R.string.pronunciation_sample_playing else R.string.pronunciation_sample),
                        { voice.player.playUrl(selected.sampleAudioUrl) { notice = "Chưa phát được câu mẫu." } },
                        background = StudyColor.Surface)
                    StudyText(stringResource(R.string.pronunciation_hint))
                    if (state.index + 1 < state.tasks.size) StudyButton(stringResource(R.string.pronunciation_next),
                        viewModel::next, background = StudyColor.Surface)
                }
            }
        }
        PracticeRoutes.RecordingRecording -> {
            val leaveRecording = {
                voice.interrupt(InterruptReason.BACKGROUND)
                actions.back()
            }
            BackHandler(onBack = leaveRecording)
            DisposableEffect(voice) {
                onDispose { voice.interrupt(InterruptReason.BACKGROUND) }
            }
            LaunchedEffect(recorder) {
                when (recorder) {
                    is RecorderState.Recorded -> actions.replace(PracticeRoutes.RecordingPreview)
                    is RecorderState.Interrupted -> actions.replace(PracticeRoutes.RecordingInterrupted)
                    is RecorderState.Failed -> { notice = (recorder as RecorderState.Failed).message; actions.back() }
                    else -> Unit
                }
            }
            val live = recorder as? RecorderState.Recording
            LaunchedEffect(recorder, task) {
                if (recorder is RecorderState.Idle && task == null) actions.replace(PracticeRoutes.Pronunciation)
            }
            StudyScreen(footer = if (live == null) null else ({
                StudyButton(stringResource(R.string.pronunciation_stop), voice::stop)
            })) {
                V2TopBar(stringResource(R.string.pronunciation_context), stringResource(R.string.pronunciation_recording), leaveRecording)
                task?.let { StudyText(it.referenceText, size = 28, lineHeight = 36) }
                if (live != null) {
                    StudyText("${clock(live.elapsedMs)} / ${clock(RecordingLimit.PRONUNCIATION.maxDurationMs)}", size = 24)
                    LinearLevel(live.level)
                }
            }
        }
        PracticeRoutes.RecordingPreview -> {
            LaunchedEffect(clip == null) {
                if (clip == null && recorder !is RecorderState.Recording) actions.replace(PracticeRoutes.Pronunciation)
            }
            StudyScreen(footer = clip?.let {
                {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StudyButton(stringResource(R.string.pronunciation_send), ::send)
                        StudyButton(stringResource(R.string.pronunciation_record_again), { startRecording(replace = true) },
                            background = StudyColor.Surface)
                    }
                }
            }) {
                V2TopBar(stringResource(R.string.pronunciation_context), stringResource(R.string.pronunciation_preview), actions.back)
                if (clip != null) {
                    StudyText(clock(clip.durationMs), size = 24)
                    StudyButton(stringResource(if (playback.playing) R.string.pronunciation_pause else R.string.pronunciation_listen),
                        voice::togglePlayback, background = StudyColor.Surface)
                }
                OperationStatus(notice, null)
            }
        }
        PracticeRoutes.RecordingInterrupted -> StudyScreen {
            V2TopBar(stringResource(R.string.pronunciation_context), stringResource(R.string.pronunciation_interrupted), actions.back)
            StudyButton(stringResource(R.string.pronunciation_record_again), { startRecording(replace = true) }, enabled = task != null)
            OperationStatus(notice, null)
        }
        PracticeRoutes.MicrophonePermission -> {
            val openSettings = rememberMicrophoneSettings { startRecording(replace = true) }
            StudyScreen {
                V2TopBar(stringResource(R.string.pronunciation_context), stringResource(R.string.pronunciation_microphone), actions.back)
                StudyButton(stringResource(R.string.pronunciation_microphone_settings), openSettings, enabled = task != null)
                OperationStatus(notice, null)
            }
        }
        PracticeRoutes.PronunciationResult -> {
            LaunchedEffect(state.guide, state.stage) {
                if (state.guide != null) actions.replace(PracticeRoutes.AnalysisError)
                else if (state.stage == null) actions.replace(PracticeRoutes.Pronunciation)
            }
            StudyScreen {
                V2TopBar(stringResource(R.string.pronunciation_result_context), stringResource(R.string.pronunciation_result_title), actions.back)
                state.attempt?.transcript?.takeIf { it.isNotBlank() }?.let { StudyText(it, size = 24) }
                ResultPanel(state, viewModel, onRetryUpload = if (clip == null) null else ({
                    viewModel.retrySubmit(clip.file.path, clip.durationMs)
                }))
                if (state.attempt?.status == "completed") StudyButton(stringResource(R.string.pronunciation_record_again), {
                    startRecording(replace = true)
                })
            }
        }
        PracticeRoutes.AnalysisError -> {
            val guide = state.guide ?: pronunciationGuide(null)
            StudyScreen {
                V2TopBar(stringResource(R.string.pronunciation_context), guide.title, actions.back)
                StudyText(guide.message)
                StudyButton(stringResource(if (guide.next == PronunciationNextStep.TRY_LATER && clip != null)
                    R.string.pronunciation_send_again else R.string.pronunciation_record_again), {
                    if (guide.next == PronunciationNextStep.TRY_LATER && clip != null) send()
                    else startRecording(replace = true)
                }, enabled = task != null)
                if (clip != null) StudyButton(
                    stringResource(if (playback.playing) R.string.pronunciation_pause else R.string.pronunciation_listen),
                    voice::togglePlayback, background = StudyColor.Surface)
                OperationStatus(notice, null)
            }
        }
    }
}

@Composable
private fun LinearLevel(level: Float) {
    androidx.compose.material3.LinearProgressIndicator(progress = { level.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth())
}

/** Grade from the backend only: "đang chấm" while pending, never a guessed or zero score. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResultPanel(state: PronunciationUiState, viewModel: PronunciationViewModel, onRetryUpload: (() -> Unit)?) {
    val attempt = state.attempt
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        when {
            state.stage == SubmissionStage.FAILED && attempt == null -> {
                OperationStatus(state.submitError, null)
                onRetryUpload?.let { StudyButton(stringResource(R.string.pronunciation_send_again), it) }
            }
            attempt?.status == "completed" -> CompletedResult(attempt)
            state.gradingSlow -> {
                StudyText(stringResource(R.string.pronunciation_grading_slow), color = StudyColor.Muted)
                StudyButton(stringResource(R.string.pronunciation_check_again), viewModel::refreshAttempt,
                    background = StudyColor.Surface, foreground = StudyColor.Text)
            }
            else -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.CircularProgressIndicator(Modifier.size(20.dp))
                StudyText(stringResource(if (state.stage == SubmissionStage.UPLOADING) R.string.pronunciation_uploading else R.string.pronunciation_grading),
                    color = StudyColor.Muted)
            }
        }
        if (state.history.isNotEmpty()) {
            StudyText(stringResource(R.string.pronunciation_history), size = 14, weight = FontWeight.ExtraBold)
            state.history.forEach { past ->
                val time = runCatching {
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(java.time.ZoneId.systemDefault())
                        .format(java.time.Instant.parse(past.createdAt))
                }.getOrDefault("—")
                StudyText("$time · " + when (past.status) {
                    "completed" -> past.score?.let { stringResource(R.string.pronunciation_score, it.toInt()) }
                        ?: stringResource(R.string.pronunciation_score_unavailable)
                    "failed" -> pronunciationGuide(past.errorCode).title
                    else -> stringResource(R.string.pronunciation_grading)
                }, size = 13, lineHeight = 18, color = StudyColor.Muted)
            }
            if (state.historyCursor != null) StudyButton(stringResource(R.string.pronunciation_history_more), { viewModel.loadHistory(more = true) },
                background = StudyColor.Surface, foreground = StudyColor.Text, enabled = !state.historyLoading)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompletedResult(attempt: PronunciationAttempt) {
    val metrics = attempt.metrics ?: return
    StudyText("${attempt.score?.toInt() ?: metrics.overall.toInt()} / 100", size = 32, lineHeight = 40, weight = FontWeight.ExtraBold)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(R.string.pronunciation_accuracy to metrics.accuracy, R.string.pronunciation_fluency to metrics.fluency,
            R.string.pronunciation_completeness to metrics.completeness).forEach { (label, value) ->
            Column(Modifier.weight(1f)) {
                StudyText(value.toInt().toString(), size = 18, weight = FontWeight.ExtraBold)
                StudyText(stringResource(label), size = 12, lineHeight = 16, color = StudyColor.Muted)
            }
        }
    }
    attempt.wordFeedback?.takeIf { it.isNotEmpty() }?.let { words ->
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            words.forEach { word ->
                val color = when (word.errorType) {
                    "none" -> StudyColor.SuccessInk
                    "mispronunciation" -> StudyColor.Warning
                    "omission" -> StudyColor.Error
                    else -> StudyColor.Muted // insertion: said but not in the sentence
                }
                val label = when (word.errorType) {
                    "none" -> R.string.pronunciation_word_correct
                    "mispronunciation" -> R.string.pronunciation_word_unclear
                    "omission" -> R.string.pronunciation_word_missing
                    else -> R.string.pronunciation_word_extra
                }
                StudyText(stringResource(label, word.word), size = 16, weight = FontWeight.Bold, color = color)
            }
        }
        StudyText(stringResource(R.string.pronunciation_legend), size = 12, lineHeight = 16, color = StudyColor.Muted)
    }
}
