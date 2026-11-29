package com.example.languagelearning.feature.practice.games

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.feature.practice.GameUiState

@Composable
fun GameScreen(state: GameUiState, actions: ScreenActions, remainingMillis: Long, hub: Boolean,
    onStart: (GameMode) -> Unit, onResume: () -> Unit, onAnswer: (String, String) -> Unit,
    onRetryAnswer: () -> Unit, onRefresh: () -> Unit, onFinish: () -> Unit, onNewRound: () -> Unit) {
    val session = state.session
    var confirmFinish by rememberSaveable(session?.id) { mutableStateOf(false) }
    var confirmLeave by rememberSaveable(session?.id) { mutableStateOf(false) }
    val timedRound = !hub && session?.open == true && remainingMillis > 0
    fun leave() { if (timedRound) confirmLeave = true else actions.back() }
    BackHandler(enabled = timedRound, onBack = ::leave)
    StudyScreen {
        V2TopBar(stringResource(R.string.games_context), stringResource(R.string.games_title), ::leave)
        if (state.busy) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CircularProgressIndicator(Modifier.size(20.dp))
            StudyText(stringResource(R.string.games_loading), color = StudyColor.Muted)
        }
        OperationStatus(state.error, null)
        if (state.needsRefresh) StudyButton(stringResource(R.string.games_reload), onRefresh, enabled = !state.busy)
        if (state.unsent != null) {
            StudyText(stringResource(R.string.games_unsent), color = StudyColor.Muted)
            StudyButton(stringResource(R.string.games_retry_answer), onRetryAnswer,
                enabled = !state.busy && !state.needsRefresh && remainingMillis > 0)
        }
        when {
            state.courseId == null -> StudyText(stringResource(R.string.games_no_course), color = StudyColor.Muted)
            session != null && !session.open -> {
                GameResult(session)
                StudyButton(stringResource(R.string.games_new_round), onNewRound, enabled = !state.busy)
            }
            hub || session == null -> {
                if (state.sessionGone) StudyText(stringResource(R.string.games_gone), color = StudyColor.Warning)
                if (state.notEnough) StudyText(stringResource(R.string.games_not_enough), color = StudyColor.Warning)
                if (session != null) {
                    StudyText(stringResource(R.string.games_has_session))
                    StudyButton(stringResource(R.string.games_resume), onResume, enabled = !state.busy)
                } else {
                    StudyText(stringResource(R.string.games_intro), size = 14, lineHeight = 21, color = StudyColor.Muted)
                    GameMode.entries.forEach { mode ->
                        StudyButton(stringResource(if (mode == GameMode.MATCHING) R.string.games_matching else R.string.games_quiz),
                            { onStart(mode) }, enabled = !state.busy && !state.needsRefresh && (state.pendingMode == null || state.pendingMode == mode))
                    }
                }
            }
            else -> {
                StudyPanel(color = StudyColor.Highlight) {
                    StudyText(stringResource(R.string.games_progress, session.answered, session.questions.size, session.score), weight = FontWeight.Bold)
                    val seconds = (remainingMillis + 999) / 1000
                    StudyText(stringResource(R.string.games_time, seconds / 60, seconds % 60), color = if (seconds == 0L) StudyColor.Warning else StudyColor.Heading)
                }
                if (remainingMillis == 0L) {
                    StudyText(stringResource(R.string.games_time_up), color = StudyColor.Warning)
                    StudyButton(stringResource(R.string.games_reload), onRefresh, enabled = !state.busy)
                }
                val enabled = !state.busy && !state.needsRefresh && state.unsent == null && remainingMillis > 0
                state.lastResult?.let { result ->
                    val prompt = session.questions.firstOrNull { it.id == result.questionId }?.prompt.orEmpty()
                    StudyText(stringResource(if (result.correct) R.string.games_correct else R.string.games_wrong, prompt),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        color = if (result.correct) StudyColor.SuccessInk else StudyColor.Warning)
                }
                if (session.mode == GameMode.MATCHING.code) MatchingBoard(session, enabled, onAnswer)
                else QuizQuestion(state.currentQuestion, enabled, onAnswer)
                StudyButton(stringResource(R.string.games_finish), { confirmFinish = true },
                    background = StudyColor.Surface, foreground = StudyColor.Text, enabled = enabled)
            }
        }
    }
    if (confirmFinish) AlertDialog(onDismissRequest = { confirmFinish = false },
        title = { Text(stringResource(R.string.games_finish)) },
        text = { Text(stringResource(R.string.games_finish_note)) },
        confirmButton = { TextButton(onClick = { confirmFinish = false; onFinish() }) { Text(stringResource(R.string.games_finish)) } },
        dismissButton = { TextButton(onClick = { confirmFinish = false }) { Text(stringResource(R.string.games_continue)) } })
    if (confirmLeave) AlertDialog(onDismissRequest = { confirmLeave = false },
        title = { Text(stringResource(R.string.games_leave_title)) },
        text = { Text(stringResource(R.string.games_leave_note)) },
        confirmButton = { TextButton({ confirmLeave = false; actions.back() }) { Text(stringResource(R.string.exercise_leave)) } },
        dismissButton = { TextButton({ confirmLeave = false }) { Text(stringResource(R.string.games_continue)) } })
}

@Composable
private fun QuizQuestion(question: GameQuestion?, enabled: Boolean, onAnswer: (String, String) -> Unit) {
    if (question == null) return
    StudyText(question.prompt, size = 26, lineHeight = 34, weight = FontWeight.ExtraBold)
    question.options.forEach { option ->
        StudyButton(option.text, { onAnswer(question.id, option.id) },
            background = StudyColor.Surface, foreground = StudyColor.Text, enabled = enabled)
    }
}

@Composable
private fun MatchingBoard(session: GameSession, enabled: Boolean, onAnswer: (String, String) -> Unit) {
    var selected by rememberSaveable(session.id) { mutableStateOf<String?>(null) }
    val question = session.questions.firstOrNull { it.id == selected && it.answer == null }
    StudyText(stringResource(R.string.games_matching_hint), size = 14, color = StudyColor.Muted)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            session.questions.forEach { item ->
                val active = question?.id == item.id
                StudyButton(if (active) "✓ ${item.prompt}" else item.prompt, { selected = item.id },
                    modifier = Modifier.semantics { this.selected = active },
                    background = if (question?.id == item.id) StudyColor.Highlight else StudyColor.Surface,
                    foreground = StudyColor.Text, enabled = enabled && item.answer == null)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Keep the server's shared bank and opaque option IDs, including duplicate gloss texts.
            session.questions.firstOrNull()?.options.orEmpty().forEach { option ->
                StudyButton(option.text, { question?.let { onAnswer(it.id, option.id) } },
                    background = StudyColor.Surface, foreground = StudyColor.Text, enabled = enabled && question != null)
            }
        }
    }
}

@Composable
private fun GameResult(session: GameSession) {
    StudyText(stringResource(if (session.status == "expired") R.string.games_expired else R.string.games_completed),
        size = 24, weight = FontWeight.ExtraBold)
    StudyText(stringResource(R.string.games_score, session.score), size = 32, weight = FontWeight.ExtraBold)
    StudyText(stringResource(R.string.games_summary, session.correct, session.questions.size, session.answered))
    session.questions.forEach { question ->
        StudyPanel(color = StudyColor.Surface) {
            StudyText(question.prompt, weight = FontWeight.Bold)
            val selected = question.options.firstOrNull { it.id == question.answer?.selectedId }?.text
            val answerLabel = when (question.answer?.correct) {
                true -> R.string.games_correct
                false -> R.string.games_wrong
                null -> R.string.games_unanswered
            }
            StudyText(stringResource(answerLabel, selected.orEmpty()),
                color = if (question.answer?.correct == true) StudyColor.SuccessInk else StudyColor.Warning)
            question.options.firstOrNull { it.id == question.correctId }?.let {
                StudyText(stringResource(R.string.games_correct_answer, it.text), size = 14, color = StudyColor.Muted)
            }
        }
    }
}
