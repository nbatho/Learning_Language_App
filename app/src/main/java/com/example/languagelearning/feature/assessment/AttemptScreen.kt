package com.example.languagelearning.feature.assessment

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.languagelearning.domain.model.AnswerValue
import com.example.languagelearning.domain.model.ContentItem
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import kotlinx.coroutines.delay

private fun clock(ms: Long) = "%02d:%02d".format(ms / 60_000, ms / 1000 % 60)

/** TEST-03: every section and item of the attempt, autosaved, with the server-set deadline. */
@Composable
fun AttemptRoute(actions: ScreenActions, viewModel: AttemptViewModel, voice: VoiceRecorder?, userId: String?,
    onOpenResult: (String) -> Unit = {},
    onSubmitted: (com.example.languagelearning.domain.model.AssessmentAttempt) -> Unit = {}) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var remaining by remember(state.content?.expiresAt) { mutableLongStateOf(viewModel.remainingMillis(state.content)) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    var confirmLeave by rememberSaveable { mutableStateOf(false) }
    var showQuestions by rememberSaveable { mutableStateOf(false) }
    fun leave() {
        if (state.content != null && !state.contentClosed && state.submitted == null) confirmLeave = true
        else actions.back()
    }
    BackHandler(onBack = ::leave)
    LaunchedEffect(state.content) {
        while (true) { remaining = viewModel.remainingMillis(); viewModel.tick(); delay(1_000) }
    }
    LaunchedEffect(state.submitted) {
        val submitted = state.submitted ?: return@LaunchedEffect
        onSubmitted(submitted); viewModel.submittedHandled(); actions.replace(AssessmentRoutes.TestResultPending)
    }
    LaunchedEffect(state.attemptId) { if (state.attemptId == null) actions.replace(AssessmentRoutes.AssessmentHome) }
    val item = state.item
    StudyScreen(footer = if (state.contentClosed || state.content == null) null else ({
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.attempt_previous), { viewModel.select(state.index - 1) }, Modifier.weight(1f),
                background = StudyColor.Surface, foreground = StudyColor.Text, enabled = state.index > 0)
            if (state.index < state.items.lastIndex && !state.timeUp) StudyButton(stringResource(R.string.attempt_next), { viewModel.select(state.index + 1) }, Modifier.weight(1f))
            else StudyButton(stringResource(R.string.attempt_submit), { confirm = true }, Modifier.weight(1f), enabled = !state.submitting && !state.busy && state.content != null)
        }
    })) {
        V2TopBar(stringResource(R.string.attempt_context), if (state.items.isEmpty()) "" else stringResource(R.string.attempt_position, state.index + 1, state.items.size), ::leave)
        if (state.content != null) StudyText(if (state.timeUp) stringResource(R.string.attempt_time_up) else stringResource(R.string.attempt_remaining, clock(remaining)),
            weight = FontWeight.ExtraBold, color = if (state.timeUp || remaining < 60_000) StudyColor.Error else StudyColor.Heading)
        if (state.items.isNotEmpty() && !state.contentClosed) StudyButton(stringResource(R.string.attempt_question_grid), {
            showQuestions = !showQuestions
        }, background = StudyColor.Surface)
        if (showQuestions && !state.contentClosed) QuestionGrid(state) {
            viewModel.select(it)
            showQuestions = false
        }
        when {
            state.contentClosed -> {
                StudyText(stringResource(R.string.attempt_closed))
                StudyButton(stringResource(R.string.attempt_view_result), {
                    state.attemptId?.let(onOpenResult)
                    actions.replace(AssessmentRoutes.TestResultPending)
                })
                if (state.submitError == null) StudyButton(stringResource(R.string.attempt_submit), { confirm = true },
                    enabled = !state.submitting && !state.busy, background = StudyColor.Surface)
            }
            state.loading && state.content == null -> CircularProgressIndicator(Modifier.size(24.dp))
            state.error != null && state.content == null -> { OperationStatus(state.error, null); StudyButton(stringResource(R.string.assessment_retry), viewModel::reload) }
        }
        OperationStatus(state.submitError, null)
        if (state.busy) StudyText(stringResource(R.string.attempt_saving_wait), size = 13, color = StudyColor.Muted)
        if (item != null && !state.contentClosed) ItemCard(item, state, viewModel, voice, userId)
    }
    if (confirm) {
        AlertDialog(onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.attempt_confirm_title)) },
            text = { Text(buildString {
                append(stringResource(R.string.attempt_confirm_body))
                if (state.unanswered > 0) append(" ").append(stringResource(R.string.attempt_confirm_unanswered, state.unanswered))
                if (state.blankEssaySections > 0) append(" ").append(stringResource(R.string.attempt_confirm_blank_essay, state.blankEssaySections))
                if (state.failed > 0) append(" ").append(stringResource(R.string.attempt_confirm_failed, state.failed))
            }) },
            confirmButton = { TextButton({ confirm = false; viewModel.submit() }) { Text(stringResource(R.string.attempt_submit)) } },
            dismissButton = { TextButton({ confirm = false }) { Text(stringResource(R.string.attempt_keep_working)) } })
    }
    if (confirmLeave) AlertDialog(onDismissRequest = { confirmLeave = false },
        title = { Text(stringResource(R.string.attempt_leave_title)) },
        text = { Text(stringResource(if (state.timeUp) R.string.attempt_leave_expired else R.string.attempt_leave_note)) },
        confirmButton = { TextButton({ confirmLeave = false; actions.back() }) { Text(stringResource(R.string.exercise_leave)) } },
        dismissButton = { TextButton({ confirmLeave = false }) { Text(stringResource(R.string.attempt_keep_working)) } })
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionGrid(state: AttemptUiState, onSelected: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        state.items.forEachIndexed { index, item ->
            val answered = state.answers[item.id]?.let { it.value != null || it.mediaId != null } == true
            val active = state.index == index
            val label = stringResource(if (answered) R.string.attempt_question_answered else R.string.attempt_question_unanswered, index + 1)
            androidx.compose.material3.OutlinedButton({ onSelected(index) }, Modifier.heightIn(min = 48.dp).semantics {
                contentDescription = label
                selected = active
            }, contentPadding = PaddingValues(horizontal = 10.dp)) {
                Text(if (active) "› ${index + 1}" else if (answered) "✓ ${index + 1}" else "${index + 1}")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ItemCard(item: ContentItem, state: AttemptUiState, viewModel: AttemptViewModel, voice: VoiceRecorder?, userId: String?) {
    val answer = state.answers[item.id] ?: LocalAnswer()
    val locked = state.timeUp || !item.answerable
    var audioPending by remember(item.id) { mutableStateOf(false) }
    var audioError by remember(item.id) { mutableStateOf(false) }
    DisposableEffect(item.id, voice) { onDispose { voice?.player?.release() } }
    StudyText("${skillLabel(item.skill)} · ${stringResource(R.string.attempt_points, item.points.toString().removeSuffix(".0"))}", size = 12, color = StudyColor.Muted)
    item.stimulus?.let { stimulus ->
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Border) {
            stimulus.text?.let { StudyText(it, size = 15, lineHeight = 22) }
            when {
                stimulus.type == "audio" && stimulus.mediaUrl != null && voice != null -> {
                    val max = state.content?.listeningMaxPlays
                    val played = state.plays[item.id] ?: 0
                    StudyButton(if (max == null) stringResource(R.string.attempt_listen) else stringResource(R.string.attempt_listen_left, (max - played).coerceAtLeast(0)),
                        {
                            audioError = false
                            val url = resolveMediaUrl(stimulus.mediaUrl)
                            if (url == null) audioError = true else {
                                audioPending = true
                                voice.player.playUrl(url, onStarted = { audioPending = false; viewModel.play(item.id) },
                                    onError = { audioPending = false; audioError = true })
                            }
                        }, enabled = !state.timeUp && (max == null || played < max), loading = audioPending,
                        background = StudyColor.Surface, foreground = StudyColor.Text)
                    if (audioError) OperationStatus(stringResource(R.string.dict_audio_error), null)
                }
                stimulus.mediaUrl != null -> StudyText(stringResource(R.string.attempt_image_unavailable), size = 12, color = StudyColor.Muted)
            }
        }
    }
    StudyText(item.prompt, size = 18, lineHeight = 26, weight = FontWeight.ExtraBold)
    if (!item.answerable) {
        StudyText(stringResource(R.string.attempt_not_supported), color = StudyColor.Muted)
        return
    }
    when (item.type) {
        "multiple_choice", "true_false_not_given" -> Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) { item.options.forEach { option ->
            val selected = (answer.value as? AnswerValue.Text)?.text == option.id
            StudyPanel(Modifier.selectable(selected, enabled = !locked, role = Role.RadioButton) { viewModel.choose(item.id, option.id) },
                color = if (selected) StudyColor.Highlight else StudyColor.Surface, border = StudyColor.Border) {
                StudyText(if (selected) "✓ ${option.text}" else option.text, weight = if (selected) FontWeight.ExtraBold else FontWeight.Normal)
                option.pinyin?.let { StudyText(it, size = 13, color = StudyColor.Muted) }
            }
        } }
        "ordering" -> {
            val order = (answer.value as? AnswerValue.Options)?.optionIds.orEmpty()
            StudyText(stringResource(R.string.attempt_ordering_hint), size = 13, color = StudyColor.Muted)
            StudyText(order.mapNotNull { id -> item.options.firstOrNull { it.id == id }?.text }.joinToString(" "), weight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item.options.forEach { option ->
                    val position = order.indexOf(option.id)
                    StudyButton(if (position >= 0) "${position + 1}. ${option.text}" else option.text, { viewModel.toggleOrder(item.id, option.id) },
                        background = if (position >= 0) StudyColor.Highlight else StudyColor.Surface, foreground = StudyColor.Text, enabled = !locked)
                }
            }
        }
        "matching" -> {
            val pairs = (answer.value as? AnswerValue.Pairs)?.pairs.orEmpty()
            StudyText(stringResource(R.string.attempt_matching_hint), size = 13, color = StudyColor.Muted)
            item.prompts.forEach { prompt ->
                StudyPanel(color = StudyColor.Surface, border = StudyColor.Border) {
                    StudyText(prompt.text, weight = FontWeight.ExtraBold)
                    prompt.pinyin?.let { StudyText(it, size = 13, color = StudyColor.Muted) }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item.options.forEach { option ->
                            val chosen = pairs[prompt.id] == option.id
                            val usedElsewhere = !chosen && option.id in pairs.values
                            StudyButton(if (chosen) "✓ ${option.text}" else option.text, { viewModel.match(item.id, prompt.id, option.id) },
                                modifier = Modifier.semantics { selected = chosen },
                                background = if (chosen) StudyColor.Highlight else StudyColor.Surface,
                                foreground = if (usedElsewhere) StudyColor.Muted else StudyColor.Text, enabled = !locked)
                        }
                    }
                }
            }
        }
        "short_answer" -> {
            var text by remember(item.id) { mutableStateOf((answer.value as? AnswerValue.Text)?.text.orEmpty()) }
            StudyField(stringResource(R.string.attempt_short_answer), "", "", text,
                { text = it.take(SHORT_ANSWER_MAX); viewModel.write(item.id, it) }, enabled = !locked)
        }
        "writing" -> {
            var text by remember(item.id) { mutableStateOf((answer.value as? AnswerValue.Text)?.text.orEmpty()) }
            StudyField(stringResource(R.string.attempt_answer), "", "", text, { text = it; viewModel.write(item.id, it) }, multiline = true, enabled = !locked)
        }
        "speaking" -> SpeakingAnswer(item, answer, locked, viewModel, voice, userId)
    }
    StudyText(when {
        answer.uploading -> stringResource(R.string.attempt_uploading)
        answer.state == SaveState.SAVING || answer.state == SaveState.WAITING -> stringResource(R.string.attempt_saving)
        answer.state == SaveState.FAILED -> answer.error ?: stringResource(R.string.attempt_save_failed)
        answer.value != null || answer.mediaId != null -> stringResource(R.string.attempt_saved)
        else -> ""
    }, size = 12, color = if (answer.state == SaveState.FAILED) StudyColor.Error else StudyColor.Muted)
    if (answer.state == SaveState.FAILED && !answer.uploading && item.type != "speaking") StudyButton(stringResource(R.string.attempt_retry_save), { viewModel.retry(item.id) },
        background = StudyColor.Surface, foreground = StudyColor.Text)
    if (answer.state != SaveState.FAILED && answer.error != null) StudyText(answer.error, size = 12, color = StudyColor.Muted)
}

@Composable
private fun SpeakingAnswer(item: ContentItem, answer: LocalAnswer, locked: Boolean, viewModel: AttemptViewModel, voice: VoiceRecorder?, userId: String?) {
    if (voice == null || userId == null) return
    val recorder by voice.recorder.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var notice by remember(item.id) { mutableStateOf<String?>(null) }
    var needsSettings by remember(item.id) { mutableStateOf(false) }
    DisposableEffect(item.id, voice) {
        onDispose { voice.cancelPermissionRequest(); voice.interrupt(InterruptReason.BACKGROUND) }
    }
    val target = remember(item.id, userId) { recordingFile(context, userId, "assessment-${item.id}") }
    LaunchedEffect(recorder) {
        val done = recorder as? RecorderState.Recorded ?: return@LaunchedEffect
        if (done.clip.file == target) { viewModel.recorded(item.id, done.clip.file.path, done.clip.durationMs); voice.recorder.discard() }
    }
    fun startRecording() {
        if (locked || answer.uploading) return
        fun handle(result: StartResult) {
            needsSettings = result == StartResult.PERMISSION_DENIED
            notice = when (result) {
                StartResult.STARTED, StartResult.ALREADY_RECORDING -> null
                StartResult.NEEDS_PERMISSION -> "Cần quyền micro để ghi âm. Hãy cho phép khi ứng dụng hỏi lại."
                StartResult.PERMISSION_DENIED -> "Micro chưa được cho phép. Bật quyền micro trong Cài đặt của máy."
                StartResult.AUDIO_BUSY -> "Micro đang bận (có thể do cuộc gọi). Hãy thử lại sau."
            }
        }
        val result = voice.start(target, RecordingLimit.ASSESSMENT, ::handle)
        if (result != StartResult.NEEDS_PERMISSION) handle(result)
    }
    val openSettings = rememberMicrophoneSettings(::startRecording)
    val live = recorder as? RecorderState.Recording
    if (live != null) {
        StudyText(stringResource(R.string.attempt_recording, clock(live.elapsedMs), clock(RecordingLimit.ASSESSMENT.maxDurationMs)), weight = FontWeight.Bold)
        StudyButton(stringResource(R.string.attempt_stop), voice::stop)
    } else {
        StudyButton(stringResource(if (answer.mediaId != null) R.string.attempt_record_again else R.string.attempt_record),
            ::startRecording, enabled = !locked && !answer.uploading)
    }
    val recorderNotice = when (val r = recorder) {
        is RecorderState.Interrupted -> "Bản ghi bị gián đoạn và chưa được gửi. Hãy ghi lại."
        is RecorderState.Failed -> r.message
        else -> null
    }
    (notice ?: recorderNotice)?.let { StudyText(it, size = 12, color = StudyColor.Error) }
    if (needsSettings) TextButton(openSettings, enabled = !locked) { Text(stringResource(R.string.open_app_settings)) }
}
