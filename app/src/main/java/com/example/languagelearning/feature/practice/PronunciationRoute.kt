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
import com.example.languagelearning.core.ui.v2.V2Bindings
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.domain.model.PronunciationAttempt
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

/** Which flow the shared recording screens (PRACTICE-05/06/13/14) belong to. */
enum class RecordingFlow { PRONUNCIATION, SELF_PRACTICE }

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
    voice: VoiceRecorder, userId: String?, flow: MutableState<RecordingFlow>) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val recorder by voice.recorder.state.collectAsStateWithLifecycle()
    val playback by voice.player.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var notice by remember { mutableStateOf<String?>(null) }
    val task = state.task
    val clip = (recorder as? RecorderState.Recorded)?.clip
    DisposableEffect(route, voice) {
        onDispose { voice.cancelPermissionRequest() }
    }

    fun startRecording(replace: Boolean) {
        val owner = userId ?: return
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
            LaunchedEffect(Unit) { flow.value = RecordingFlow.PRONUNCIATION }
            V2Screen(route, actions, V2Bindings(
                handlers = mapOf(
                    "Audio" to { task?.let { voice.player.playUrl(it.sampleAudioUrl) { notice = "Chưa phát được câu mẫu." } } },
                    "CTA / Bắt đầu ghi âm" to { if (task != null) startRecording(replace = false) },
                ),
                texts = mapOf(
                    "HSK · Phát âm" to stringResource(R.string.pronunciation_context),
                    "Nói lời chào đầu tiên" to stringResource(R.string.pronunciation_title),
                    "1 / 10" to (if (state.tasks.isEmpty()) "" else "${state.index + 1} / ${state.tasks.size}"),
                    "你好" to task?.referenceText.orEmpty(),
                    "nǐ hǎo" to "",
                    "Nghe phát âm" to stringResource(if (playback.playing) R.string.pronunciation_sample_playing else R.string.pronunciation_sample),
                    "Xin chào · nghe mẫu 2 lần rồi ghi âm" to stringResource(R.string.pronunciation_hint),
                ),
                // The design's "simulate a denied microphone" link becomes "next sentence".
                slots = mapOf("Demo link" to {
                    if (state.index + 1 < state.tasks.size) StudyButton(stringResource(R.string.pronunciation_next), viewModel::next,
                        background = StudyColor.Surface, foreground = StudyColor.Text)
                }),
                busy = state.loading,
                error = state.error ?: notice,
                message = if (state.empty) stringResource(R.string.pronunciation_empty) else null,
            ))
        }
        PracticeRoutes.RecordingRecording -> {
            val leaveRecording = {
                voice.interrupt(InterruptReason.BACKGROUND)
                actions.back()
            }
            BackHandler(onBack = leaveRecording)
            DisposableEffect(voice) {
                onDispose { voice.recorder.interrupt(InterruptReason.BACKGROUND) }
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
            V2Screen(route, actions, V2Bindings(
                handlers = mapOf("CTA / Dừng và nghe lại" to voice::stop, "Back" to leaveRecording),
                texts = mapOf(
                    "HSK · Ghi âm" to stringResource(R.string.pronunciation_context),
                    "你好" to task?.referenceText.orEmpty(), "nǐ hǎo" to "", "xin chào" to "",
                    "00:08" to "${clock(live?.elapsedMs ?: 0)} / ${clock(RecordingLimit.PRONUNCIATION.maxDurationMs)}",
                ),
                slots = mapOf("Demo link" to { LinearLevel(live?.level ?: 0f) }),
            ))
        }
        PracticeRoutes.RecordingPreview -> {
            LaunchedEffect(clip == null) { if (clip == null && recorder !is RecorderState.Recording) actions.replace(PracticeRoutes.Pronunciation) }
            V2Screen(route, actions, V2Bindings(
                handlers = mapOf("CTA / Gửi để phân tích" to ::send, "Secondary / Ghi lại" to { startRecording(replace = true) }),
                texts = mapOf("00:08" to clock(clip?.durationMs ?: 0)),
                slots = mapOf("Demo link" to {
                    StudyButton(stringResource(if (playback.playing) R.string.pronunciation_pause else R.string.pronunciation_listen),
                        voice::togglePlayback, background = StudyColor.Surface, foreground = StudyColor.Text)
                }),
                error = notice,
            ))
        }
        PracticeRoutes.RecordingInterrupted -> V2Screen(route, actions, V2Bindings(
            handlers = mapOf("CTA / Ghi lại" to { startRecording(replace = true) }),
            // An interrupted take is discarded (core/audio), so there is nothing to listen to.
            slots = mapOf("Secondary / Nghe phần đã lưu" to {}),
            error = notice,
        ))
        PracticeRoutes.MicrophonePermission -> V2Screen(route, actions, V2Bindings(
            handlers = mapOf("293:6934" to context::openApplicationSettings, "293:6932" to actions.back),
        ))
        PracticeRoutes.PronunciationResult -> {
            LaunchedEffect(state.guide) { if (state.guide != null) actions.replace(PracticeRoutes.AnalysisError) }
            val attempt = state.attempt?.takeIf { it.status == "completed" }
            V2Screen(route, actions, V2Bindings(
                handlers = mapOf("CTA / Luyện lại" to { voice.discard(); actions.replace(PracticeRoutes.Pronunciation) }),
                texts = mapOf(
                    "Kết quả phát âm" to stringResource(R.string.pronunciation_result_context),
                    "Luyện thêm, nói rõ hơn" to (if (attempt != null) stringResource(R.string.pronunciation_result_title) else stringResource(R.string.pronunciation_grading)),
                    "Nǐ hǎo" to (attempt?.transcript ?: "—"),
                    "Chú ý chuyển thanh" to stringResource(R.string.pronunciation_word_title),
                    "Hai thanh 3 đi liền: đọc “nǐ” gần như thanh 2." to stringResource(R.string.pronunciation_word_note),
                ),
                slots = mapOf("V2/AudioPlayer" to { ResultPanel(state, viewModel) }),
            ))
        }
        PracticeRoutes.AnalysisError -> {
            val guide = state.guide ?: pronunciationGuide(null)
            V2Screen(route, actions, V2Bindings(
                handlers = mapOf(
                    "CTA / Gửi lại audio" to {
                        if (guide.next == PronunciationNextStep.TRY_LATER && clip != null) send() else startRecording(replace = true)
                    },
                    "Secondary / Nghe lại bản ghi" to { if (clip != null) actions.replace(PracticeRoutes.RecordingPreview) else startRecording(replace = true) },
                ),
                texts = mapOf(
                    "Chưa phân tích được" to guide.title,
                    "Bản ghi được giữ lại để bạn thử lại." to guide.message,
                    "Gửi lại audio" to stringResource(if (guide.next == PronunciationNextStep.TRY_LATER && clip != null) R.string.pronunciation_send_again else R.string.pronunciation_record_again),
                ),
                error = notice,
            ))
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
private fun ResultPanel(state: PronunciationUiState, viewModel: PronunciationViewModel) {
    val attempt = state.attempt
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        when {
            state.stage == SubmissionStage.FAILED && attempt == null -> {
                OperationStatus(state.submitError, null)
                StudyButton(stringResource(R.string.pronunciation_send_again), viewModel::retrySubmit)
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
