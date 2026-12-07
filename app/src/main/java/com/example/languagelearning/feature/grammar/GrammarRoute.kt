package com.example.languagelearning.feature.grammar

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.Exercise

/** Objective types the lesson exercise session can grade; the backend reports the rest as "other". */
private val objectiveTypes = setOf("multiple_choice", "ordering")

/**
 * PRACTICE-03. Answers are graded only inside a lesson practice session, so an exercise opens the
 * existing exercise flow of its lesson ([onPractice]) rather than a separate submit path.
 */
@Composable
internal fun GrammarRoute(viewModel: GrammarViewModel, actions: ScreenActions, onPractice: (Exercise) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel, state.languageCode) { viewModel.load() }
    val point = state.selected
    StudyScreen {
        V2TopBar(stringResource(R.string.grammar_context), point?.title ?: stringResource(R.string.grammar_title),
            { if (point != null) viewModel.close() else actions.back() })
        if (point == null) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.level == null, onClick = { viewModel.filter(null) },
                    label = { StudyText(stringResource(R.string.grammar_all), size = 14) })
                viewModel.levels.forEach { level ->
                    FilterChip(selected = state.level == level, onClick = { viewModel.filter(level) }, label = { StudyText(level, size = 14) })
                }
            }
            if (state.loaded && !state.loading && state.error == null && state.points.isEmpty()) {
                StudyText(stringResource(R.string.grammar_empty), color = StudyColor.Muted)
            }
            state.points.forEach { item -> V2ActionRow(item.title, item.level, "87bd7.svg", { viewModel.open(item) }) }
            RequestStatus(state.loading, state.error, stringResource(R.string.remote_retry), { viewModel.load(force = true) },
                loadingMessage = stringResource(R.string.grammar_loading))
            LoadMoreOnVisible(state.nextCursor != null && !state.loading && state.error == null, viewModel::loadMore)
        } else {
            StudyText(point.level, size = 13, weight = FontWeight.Bold, color = StudyColor.Muted)
            StudyPanel(color = StudyColor.Surface) { StudyText(point.explanation) }
            if (point.examples.isNotEmpty()) {
                StudyText(stringResource(R.string.grammar_examples), size = 18, weight = FontWeight.ExtraBold)
                point.examples.forEach { StudyText("• $it", lineHeight = 26) }
            }
            StudyText(stringResource(R.string.grammar_exercises), size = 18, weight = FontWeight.ExtraBold)
            RequestStatus(state.detailLoading, state.detailError, stringResource(R.string.remote_retry), { viewModel.open(point) },
                loadingMessage = stringResource(R.string.grammar_exercises_loading))
            if (!state.detailLoading && state.detailError == null && state.exercises.isEmpty()) {
                StudyText(stringResource(R.string.grammar_no_exercises), color = StudyColor.Muted)
            }
            if (state.exercises.isNotEmpty()) StudyText(stringResource(R.string.grammar_practice_hint), size = 13, color = StudyColor.Muted)
            state.exercises.forEach { exercise -> GrammarExerciseCard(exercise) { onPractice(exercise) } }
            StudyButton(stringResource(R.string.grammar_back), viewModel::close, background = StudyColor.Surface, foreground = StudyColor.Heading)
        }
    }
}

@Composable
private fun GrammarExerciseCard(exercise: Exercise, onPractice: () -> Unit) {
    StudyPanel(color = StudyColor.Surface) {
        StudyText(exercise.prompt, weight = FontWeight.Bold)
        exercise.options.orEmpty().forEach { option ->
            StudyText("• " + listOfNotNull(option.text, option.pinyin).joinToString(" · "), size = 14, color = StudyColor.Muted)
        }
        exercise.guidance?.let { StudyText(it, size = 13, color = StudyColor.Muted) }
        if (exercise.type !in objectiveTypes) StudyText(stringResource(R.string.grammar_other_type), size = 13, color = StudyColor.Muted)
        StudyButton(stringResource(R.string.grammar_practice), onPractice, background = StudyColor.Surface, foreground = StudyColor.Heading)
    }
}

/**
 * PRACTICE-24. Sentences this learner answered wrong (`GET /grammar/incorrect-exercises`), reached from
 * the review tab. Answers are graded only in a lesson practice session, so each row opens that flow.
 */
@Composable
internal fun GrammarRetryRoute(viewModel: GrammarViewModel, actions: ScreenActions, onPractice: (Exercise) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel, state.languageCode) { viewModel.loadRetry() }
    StudyScreen {
        V2TopBar(stringResource(R.string.grammar_context), stringResource(R.string.grammar_retry_title), { actions.back() })
        if (state.retryLoaded && !state.retryLoading && state.retryError == null && state.retry.isEmpty()) {
            StudyText(stringResource(R.string.grammar_retry_empty), color = StudyColor.Muted)
        }
        if (state.retry.isNotEmpty()) {
            StudyText(stringResource(R.string.grammar_practice_hint), size = 13, color = StudyColor.Muted)
        }
        state.retry.forEach { exercise -> GrammarExerciseCard(exercise) { onPractice(exercise) } }
        RequestStatus(state.retryLoading, state.retryError, stringResource(R.string.remote_retry),
            { viewModel.loadRetry(force = true) }, loadingMessage = stringResource(R.string.grammar_retry_loading))
        LoadMoreOnVisible(state.retryCursor != null && !state.retryLoading && state.retryError == null,
            viewModel::loadMoreRetry)
    }
}
