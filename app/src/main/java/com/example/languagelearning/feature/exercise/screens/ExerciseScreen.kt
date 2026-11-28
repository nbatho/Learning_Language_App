package com.example.languagelearning.feature.exercise.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.ExerciseOption
import com.example.languagelearning.feature.exercise.*

/** V2 writing reference: ID-based token bank, answer area, server feedback and primary bottom CTA. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseScreen(state: ExerciseUiState, onSelect: (String) -> Unit, onSubmit: () -> Unit,
    onNext: () -> Unit, onRetryQuestion: () -> Unit, onSynchronize: () -> Unit, onRestart: () -> Unit,
    onPinyin: () -> Unit, onBack: () -> Unit, onNextLesson: (() -> Unit)? = null) {
    var confirmRestart by remember { mutableStateOf(false) }
    var confirmLeave by remember { mutableStateOf(false) }
    val exercise = state.exercise
    val supported = exercise?.type in setOf("ordering", "multiple_choice")
    val editable = !state.loading && !state.busy && !state.pending && state.errorStatus != 409 && state.feedback == null
    fun leave() { if (state.busy) confirmLeave = true else onBack() }
    BackHandler { leave() }
    if (confirmRestart) AlertDialog(onDismissRequest = { confirmRestart = false },
        title = { Text(stringResource(R.string.exercise_restart)) }, text = { Text(stringResource(R.string.exercise_restart_note)) },
        confirmButton = { TextButton(onClick = { confirmRestart = false; onRestart() }) { Text(stringResource(R.string.exercise_confirm_restart)) } },
        dismissButton = { TextButton(onClick = { confirmRestart = false }) { Text(stringResource(R.string.exercise_cancel)) } })
    if (confirmLeave) AlertDialog(onDismissRequest = { confirmLeave = false },
        title = { Text(stringResource(R.string.exercise_sending)) }, text = { Text(stringResource(R.string.exercise_leave_note)) },
        confirmButton = { TextButton(onClick = { confirmLeave = false; onBack() }) { Text(stringResource(R.string.exercise_leave)) } },
        dismissButton = { TextButton(onClick = { confirmLeave = false }) { Text(stringResource(R.string.exercise_stay)) } })
    key(state.exercise?.id, state.finished, state.session?.id) {
    StudyScreen(footer = if (exercise == null || state.finished || state.session?.status == "abandoned") null else ({
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.feedback != null) {
                StudyButton(stringResource(if (state.session?.status == "completed") R.string.exercise_view_result else R.string.exercise_next),
                    onNext, enabled = !state.busy && !state.loading)
                StudyButton(stringResource(R.string.exercise_retry_question), onRetryQuestion, enabled = !state.busy,
                    background = StudyColor.Surface, foreground = StudyColor.Heading)
            } else if (supported) {
                if (!state.busy && !state.loading && !state.pending && !canSubmit(state)) {
                    val remaining = exercise.options.orEmpty().count { it.id !in state.selectedIds }
                    if (exercise.type == "ordering" && remaining > 0) {
                        StudyText(stringResource(R.string.exercise_remaining_tokens, remaining), color = StudyColor.Muted)
                    } else if (state.selectedIds.isEmpty()) {
                        StudyText(stringResource(R.string.exercise_select_option), color = StudyColor.Muted)
                    }
                }
                StudyButton(stringResource(when {
                state.busy -> R.string.exercise_sending
                state.pending -> R.string.exercise_resend
                else -> R.string.exercise_check
            }), onSubmit, Modifier.testTag("exercise-submit"), enabled = !state.busy && !state.loading &&
                ((state.pending && state.errorStatus != 409) || canSubmit(state)))
            }
        }
    })) {
        V2TopBar(state.lesson?.title ?: stringResource(R.string.remote_lessons), stringResource(R.string.exercise_title), ::leave)
        if (state.loading || state.busy) CircularProgressIndicator()
        OperationStatus(state.error, null)
        if (state.error != null) StudyButton(stringResource(R.string.exercise_sync), onSynchronize,
            enabled = !state.busy && !state.loading, background = StudyColor.Surface, foreground = StudyColor.Heading)
        if (state.pending) StudyText(stringResource(R.string.exercise_pending_note), color = StudyColor.Muted)
        when {
            state.empty -> StudyText(stringResource(R.string.exercise_empty), color = StudyColor.Muted)
            state.session?.status == "abandoned" -> StudyText(stringResource(R.string.exercise_abandoned), color = StudyColor.Muted)
            state.finished -> {
                StudyHeader(stringResource(R.string.exercise_title), stringResource(R.string.exercise_finished),
                    stringResource(R.string.exercise_first_result, state.session?.correctCount ?: 0, state.session?.totalCount ?: 0))
                StudyText(stringResource(R.string.exercise_first_score_note), color = StudyColor.Muted)
                if (onNextLesson != null) StudyButton(stringResource(R.string.exercise_next_lesson), onNextLesson)
            }
            exercise != null -> {
                state.session?.let { session ->
                    StudyText(stringResource(R.string.exercise_answered, session.answeredExerciseIds.size, session.totalCount), color = StudyColor.Muted)
                    StudyProgress(if (session.totalCount > 0) session.answeredExerciseIds.size.toFloat() / session.totalCount else 0f)
                }
                StudyText(exercise.prompt, size = 24, lineHeight = 34, weight = FontWeight.ExtraBold)
                exercise.guidance?.takeIf { it.isNotBlank() }?.let { StudyText(it, color = StudyColor.Muted) }
                if (exercise.options.orEmpty().any { !it.pinyin.isNullOrBlank() }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = state.pinyin, onCheckedChange = { onPinyin() })
                        StudyText(stringResource(R.string.exercise_pinyin), Modifier.padding(start = 8.dp), size = 14)
                    }
                }
                if (!supported || exercise.options.isNullOrEmpty()) {
                    StudyText(stringResource(R.string.exercise_unsupported), color = StudyColor.Muted)
                } else {
                    if (exercise.type == "ordering") StudyPanel(color = StudyColor.Track, border = StudyColor.Outline) {
                        StudyText(stringResource(R.string.exercise_your_answer), size = 14, weight = FontWeight.Bold)
                        if (state.selectedIds.isEmpty()) StudyText(stringResource(R.string.exercise_select_tokens), color = StudyColor.Muted)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            state.selectedIds.forEach { id -> exercise.options.firstOrNull { it.id == id }?.let {
                                ExerciseToken(it, state.pinyin, "answer-$id", true, editable) { onSelect(id) }
                            } }
                        }
                    }
                    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        exercise.options.forEach { option ->
                            val selected = option.id in state.selectedIds
                            ExerciseToken(option, state.pinyin, "option-${option.id}", selected,
                                editable && !(exercise.type == "ordering" && selected)) { onSelect(option.id) }
                        }
                    }
                }
                state.feedback?.let { feedback ->
                    StudyPanel(Modifier.testTag("exercise-feedback").semantics { liveRegion = LiveRegionMode.Polite },
                        color = if (feedback.correct) StudyColor.Highlight else StudyColor.DangerTint) {
                        StudyText(stringResource(if (feedback.correct) R.string.exercise_correct else R.string.exercise_incorrect), weight = FontWeight.Bold)
                        feedback.completedSentence?.let { StudyText(it, size = 20, lineHeight = 28) }
                        feedback.explanation?.let { StudyText(it) }
                    }
                }
            }
        }
        if (state.session != null || state.errorStatus == 409) StudyButton(stringResource(R.string.exercise_restart), { confirmRestart = true },
            enabled = !state.busy && !state.loading, background = StudyColor.Surface, foreground = StudyColor.Heading)
        StudyButton(stringResource(R.string.exercise_back_lesson), ::leave,
            background = StudyColor.Surface, foreground = StudyColor.Heading)
    }
    }
}

@Composable
private fun ExerciseToken(option: ExerciseOption, pinyin: Boolean, tag: String, selected: Boolean,
    enabled: Boolean, onClick: () -> Unit) {
    Column(Modifier.testTag(tag).clip(RoundedCornerShape(16.dp))
        .background((if (selected) StudyColor.Highlight else StudyColor.Surface).resolve())
        .border(BorderStroke(2.dp, (if (selected) StudyColor.PrimaryEdge else StudyColor.Border).resolve()), RoundedCornerShape(16.dp))
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick).semantics { this.selected = selected }
        .padding(horizontal = 16.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        StudyText(option.text, size = 17, lineHeight = 24, weight = FontWeight.ExtraBold)
        if (pinyin && !option.pinyin.isNullOrBlank()) StudyText(option.pinyin, size = 12, lineHeight = 16, color = StudyColor.Muted)
    }
}
