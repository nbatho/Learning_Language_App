package com.example.languagelearning.feature.assessment

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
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
        if (confirm) { confirm = false; return }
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
    if (confirm) {
        AssessmentSubmitConfirmation(state, onBack = { confirm = false }, onSubmit = {
            confirm = false
            viewModel.submit()
        })
        return
    }
    val item = state.item
    val next = state.items.getOrNull(state.index + 1)
    StudyScreen(gap = 14, topPadding = 12, footer = if (state.contentClosed || state.content == null) null else ({
        if (next != null && !state.timeUp) {
            StudyButton(if (next.skill == item?.skill) stringResource(R.string.attempt_next)
                else stringResource(R.string.attempt_next_skill, skillLabel(next.skill)),
                { viewModel.select(state.index + 1) })
        } else StudyButton(stringResource(R.string.attempt_submit), { confirm = true },
            enabled = !state.submitting && !state.busy)
    })) {
        if (state.items.isEmpty() || state.contentClosed) {
            V2TopBar(stringResource(R.string.attempt_context), "", ::leave)
        } else {
            val caption = item?.let { stringResource(R.string.attempt_skill_context, skillLabel(it.skill)) }
                ?: stringResource(R.string.attempt_context)
            val position = stringResource(R.string.attempt_position, state.index + 1, state.items.size)
            val questionGridLabel = stringResource(R.string.attempt_question_grid)
            V2Part(AssessmentRoutes.TestListening, "V2/TopBar", Modifier.fillMaxWidth(), V2Bindings(
                preserveGeometry = true,
                texts = mapOf(
                    "I296:7739;263:2821" to clock(remaining),
                ),
                slots = mapOf("I296:7739;263:2813" to {
                    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = questionGridLabel) {
                        showQuestions = !showQuestions
                    }) {
                        StudyText(caption, size = 12, lineHeight = 16, weight = FontWeight.Bold, color = StudyColor.Muted)
                        StudyText(position, size = 16, lineHeight = 22, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                    }
                }),
            ), ScreenActions(back = ::leave))
            StudyProgress((state.index + 1f) / state.items.size)
        }
        if (state.timeUp && !state.contentClosed) {
            StudyText(stringResource(R.string.attempt_time_up), weight = FontWeight.ExtraBold, color = StudyColor.Error)
        }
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
        if (item != null && !state.contentClosed) ItemCard(item, state, viewModel, voice, userId) {
            actions.navigate(AssessmentRoutes.ScoringCriteria)
        }
    }
    if (confirmLeave) AlertDialog(onDismissRequest = { confirmLeave = false },
        title = { Text(stringResource(R.string.attempt_leave_title)) },
        text = { Text(stringResource(if (state.timeUp) R.string.attempt_leave_expired else R.string.attempt_leave_note)) },
        confirmButton = { TextButton({ confirmLeave = false; actions.back() }) { Text(stringResource(R.string.exercise_leave)) } },
        dismissButton = { TextButton({ confirmLeave = false }) { Text(stringResource(R.string.attempt_keep_working)) } })
}

@Composable
private fun AssessmentSubmitConfirmation(state: AttemptUiState, onBack: () -> Unit, onSubmit: () -> Unit) {
    val message = buildString {
        append(stringResource(R.string.attempt_confirm_body))
        if (state.unanswered > 0) append(" ").append(stringResource(R.string.attempt_confirm_unanswered, state.unanswered))
        if (state.blankEssaySections > 0) append(" ").append(stringResource(R.string.attempt_confirm_blank_essay, state.blankEssaySections))
        if (state.failed > 0) append(" ").append(stringResource(R.string.attempt_confirm_failed, state.failed))
    }
    val rows = state.content?.sections.orEmpty().map { section ->
        val available = section.items.filter { it.answerable }
        val saved = available.count { item ->
            state.answers[item.id]?.let { it.state == SaveState.SAVED && (it.value != null || it.mediaId != null) } == true
        }
        skillLabel(section.skill) to stringResource(R.string.attempt_section_saved, saved, available.size)
    }
    V2Screen(AssessmentRoutes.SubmitTest, ScreenActions(back = onBack), V2Bindings(
        preserveGeometry = true,
        texts = mapOf("I296:8106;282:4206" to message),
        slots = mapOf(
            "296:8087" to {
                AssessmentScoreList(stringResource(R.string.attempt_sections_to_submit), rows)
            },
            "Primary action" to {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyButton(stringResource(R.string.attempt_submit), onSubmit, enabled = !state.busy && !state.submitting)
                    StudyButton(stringResource(R.string.attempt_keep_working), onBack,
                        background = StudyColor.Surface, border = StudyColor.Outline)
                }
            },
        ),
    ))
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
private fun ItemCard(
    item: ContentItem, state: AttemptUiState, viewModel: AttemptViewModel,
    voice: VoiceRecorder?, userId: String?, openRubric: () -> Unit,
) {
    val answer = state.answers[item.id] ?: LocalAnswer()
    val locked = state.timeUp || !item.answerable
    var audioPending by remember(item.id) { mutableStateOf(false) }
    var audioError by remember(item.id) { mutableStateOf(false) }
    DisposableEffect(item.id, voice) { onDispose { voice?.player?.release() } }
    item.stimulus?.let { stimulus ->
        if (stimulus.type == "audio" && stimulus.mediaUrl != null && voice != null) {
            val max = state.content?.listeningMaxPlays
            val played = state.plays[item.id] ?: 0
            val disabled = state.timeUp || audioPending || (max != null && played >= max)
            V2Part(AssessmentRoutes.TestListening, "V2/AudioPlayer", Modifier.fillMaxWidth(), V2Bindings(
                preserveGeometry = true, busy = disabled,
                texts = mapOf(
                    "I296:7762;282:4109" to when {
                        audioPending -> stringResource(R.string.operation_loading)
                        max != null -> stringResource(R.string.attempt_listen_left, (max - played).coerceAtLeast(0))
                        else -> stringResource(R.string.attempt_listen)
                    },
                ),
                handlers = mapOf("296:7762" to {
                    audioError = false
                    val url = resolveMediaUrl(stimulus.mediaUrl)
                    if (url == null) audioError = true else {
                        audioPending = true
                        voice.player.playUrl(url, onStarted = { audioPending = false; viewModel.play(item.id) },
                            onError = { audioPending = false; audioError = true })
                    }
                }),
            ))
            stimulus.text?.let { StudyText(it, size = 15, lineHeight = 22) }
            if (audioError) OperationStatus(stringResource(R.string.dict_audio_error), null)
        } else if (stimulus.type == "text" && stimulus.text != null && item.skill == "reading") {
            V2Part(AssessmentRoutes.TestReading, "296:7847", Modifier.fillMaxWidth(), V2Bindings(
                preserveGeometry = true,
                texts = mapOf("I296:7847;282:4234" to stringResource(R.string.assessment_reading_passage),
                    "I296:7847;282:4235" to stimulus.text),
            ))
        } else {
            StudyPanel(color = StudyColor.Surface, border = StudyColor.Border) {
                stimulus.text?.let { StudyText(it, size = 15, lineHeight = 22) }
                if (stimulus.mediaUrl != null) {
                    StudyText(stringResource(R.string.attempt_image_unavailable), size = 12, color = StudyColor.Muted)
                }
            }
        }
    }
    val promptLayout = when (item.skill) {
        "writing" -> AssessmentRoutes.TestWriting to "296:7914"
        "speaking" -> AssessmentRoutes.TestSpeaking to "296:7978"
        else -> null
    }
    if (promptLayout != null) {
        val (route, id) = promptLayout
        V2Part(route, id, Modifier.fillMaxWidth(), V2Bindings(
            preserveGeometry = true,
            texts = mapOf("I$id;282:4234" to skillLabel(item.skill), "I$id;282:4235" to item.prompt),
        ))
    } else StudyText(item.prompt, size = 17, lineHeight = 24, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
    if (!item.answerable) {
        StudyText(stringResource(R.string.attempt_not_supported), color = StudyColor.Muted)
        return
    }
    when (item.type) {
        "multiple_choice", "true_false_not_given" -> Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item.options.forEachIndexed { index, option ->
                val selected = (answer.value as? AnswerValue.Text)?.text == option.id
                AssessmentOption(index, option.text, option.pinyin, selected, !locked) { viewModel.choose(item.id, option.id) }
            }
        }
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
            StudyField(stringResource(R.string.attempt_answer), "", "", text, { text = it; viewModel.write(item.id, it) },
                multiline = true, enabled = !locked, fieldBorder = StudyColor.PrimaryEdge)
            V2Part(AssessmentRoutes.TestWriting, "296:7934", Modifier.fillMaxWidth(), V2Bindings(
                preserveGeometry = true, handlers = mapOf("296:7934" to openRubric),
            ))
        }
        "speaking" -> SpeakingAnswer(item, answer, locked, viewModel, voice, userId)
    }
    val answerStatus = when {
        answer.uploading -> stringResource(R.string.attempt_uploading)
        answer.state == SaveState.SAVING || answer.state == SaveState.WAITING -> stringResource(R.string.attempt_saving)
        answer.state == SaveState.FAILED -> answer.error ?: stringResource(R.string.attempt_save_failed)
        answer.value != null || answer.mediaId != null -> stringResource(R.string.attempt_saved)
        else -> null
    }
    answerStatus?.let { StudyText(it, size = 12, lineHeight = 17,
        color = if (answer.state == SaveState.FAILED) StudyColor.Error else StudyColor.Muted) }
    if (answer.state == SaveState.FAILED && !answer.uploading && item.type != "speaking") StudyButton(stringResource(R.string.attempt_retry_save), { viewModel.retry(item.id) },
        background = StudyColor.Surface, foreground = StudyColor.Text)
    if (answer.state != SaveState.FAILED && answer.error != null) StudyText(answer.error, size = 12, color = StudyColor.Muted)
}

@Composable
private fun AssessmentOption(index: Int, text: String, pinyin: String?, selected: Boolean, enabled: Boolean, choose: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val edge = (if (selected) StudyColor.Blue else StudyColor.Border).resolve()
    Row(Modifier.fillMaxWidth().clip(shape).selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = choose)
        .background(edge).padding(bottom = 2.dp)
        .background((if (selected) StudyColor.BlueTint else StudyColor.Surface).resolve(), shape).border(2.dp, edge, shape)
        .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp).background((if (selected) StudyColor.Blue else StudyColor.Track).resolve(), CircleShape),
            contentAlignment = Alignment.Center) {
            val label = if (index < 26) ('A' + index).toString() else (index + 1).toString()
            StudyText(label, size = 14, lineHeight = 20, weight = FontWeight.ExtraBold)
        }
        Column(Modifier.weight(1f)) {
            StudyText(text, size = 16, lineHeight = 22, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            pinyin?.let { StudyText(it, size = 13, lineHeight = 18, color = StudyColor.Muted) }
        }
    }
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
        if (done.clip.file == target) { viewModel.recorded(item.id, done.clip.file.path, done.clip.durationMs); voice.recorder.resetToIdle() }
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
    StudyPanel(color = StudyColor.Track, gap = 12) {
        if (live != null) {
            StudyText(stringResource(R.string.attempt_recording, clock(live.elapsedMs), clock(RecordingLimit.ASSESSMENT.maxDurationMs)),
                size = 24, lineHeight = 32, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            StudyButton(stringResource(R.string.attempt_stop), voice::stop)
        } else {
            StudyButton(stringResource(if (answer.mediaId != null) R.string.attempt_record_again else R.string.attempt_record),
                ::startRecording, enabled = !locked, loading = answer.uploading)
        }
    }
    val recorderNotice = when (val r = recorder) {
        is RecorderState.Interrupted -> "Bản ghi bị gián đoạn và chưa được gửi. Hãy ghi lại."
        is RecorderState.Failed -> r.message
        else -> null
    }
    (notice ?: recorderNotice)?.let { StudyText(it, size = 12, color = StudyColor.Error) }
    if (needsSettings) TextButton(openSettings, enabled = !locked) { Text(stringResource(R.string.open_app_settings)) }
}
