package com.example.languagelearning.feature.review

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.Exercise
import com.example.languagelearning.feature.lookup.LexemeDetails
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes
import com.example.languagelearning.feature.review.navigation.ReviewRoutes
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal fun flashcardRoute(languageCode: String) = if (languageCode == "en") ReviewRoutes.FlashcardFrontEnglish else ReviewRoutes.FlashcardFrontChinese

private val dueFormat = DateTimeFormatter.ofPattern("HH:mm dd/MM")

/** REVIEW-01/09: what is due, unsynced ratings and grammar items to retry. */
@Composable
internal fun ReviewHomeRoute(viewModel: ReviewViewModel, actions: ScreenActions,
    grammarEnabled: Boolean, vocabularyEnabled: Boolean, onGrammarExercise: (Exercise) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, viewModel, state.languageCode, state.courseId) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) { viewModel.load(force = true) }
    }
    val english = state.languageCode == "en"
    val cards = state.queue.size - state.index.coerceAtMost(state.queue.size)
    StudyScreen(footer = if (cards <= 0) null else ({
        StudyButton(stringResource(R.string.srs_start, cards), { actions.navigate(flashcardRoute(state.languageCode)) }, enabled = !state.loading)
    })) {
        StudyHeader(stringResource(if (english) R.string.srs_context_en else R.string.srs_context_zh),
            stringResource(R.string.srs_title), stringResource(R.string.srs_subtitle))
        // A placeholder card until the first count; the saved count (if any) shows meanwhile.
        if (state.loading && !state.loaded && !state.savedSummary) StudySkeleton(lines = 2, description = stringResource(R.string.srs_loading))
        RequestStatus(false, state.error, stringResource(R.string.remote_retry), { viewModel.load(force = true) })
        SyncStatus(state, viewModel::sync)
        OperationStatus(null, state.message)
        if (state.loaded || state.savedSummary) StudyPanel(color = StudyColor.Highlight) {
            StudyText(stringResource(R.string.srs_due_count, state.dueCount), size = 24, lineHeight = 32, weight = FontWeight.ExtraBold)
            state.nextDueAt?.let { StudyText(stringResource(R.string.srs_next_due, formatDue(it)), color = StudyColor.Heading) }
        }
        if (state.empty) StudyPanel(color = StudyColor.Surface) {
            StudyText(stringResource(R.string.srs_empty), weight = FontWeight.Bold)
            if (vocabularyEnabled) StudyText(stringResource(R.string.srs_empty_hint), color = StudyColor.Muted)
        }
        if (vocabularyEnabled) V2ActionRow(stringResource(R.string.dict_topic_add), stringResource(R.string.dict_topics_description), "87bd7.svg",
            { actions.navigate(PracticeRoutes.TopicVocabulary) })
        StudyNavigationRow(stringResource(R.string.srs_manage_cards), stringResource(R.string.srs_manage_cards_description),
            { actions.navigate(ReviewRoutes.ManageCards) })
        if (grammarEnabled) {
            StudyText(stringResource(R.string.srs_grammar_title), size = 18, weight = FontWeight.ExtraBold)
            OperationStatus(state.grammarError, null)
            if (state.grammarLoading && state.grammarToRetry.isEmpty()) StudySkeleton(lines = 1)
            if (state.loaded && !state.grammarLoading && state.grammarError == null && state.grammarToRetry.isEmpty()) {
                StudyText(stringResource(R.string.srs_grammar_empty), color = StudyColor.Muted)
            }
            state.grammarToRetry.forEach { exercise ->
                V2ActionRow(exercise.prompt, stringResource(R.string.grammar_practice), "87bd7.svg", { onGrammarExercise(exercise) }, plain = true)
            }
            StudyNavigationRow(stringResource(R.string.srs_grammar_open), stringResource(R.string.srs_grammar_open_description),
                { actions.navigate(PracticeRoutes.GrammarLevels) })
        }
    }
}

@Composable
private fun SyncStatus(state: ReviewUiState, onSync: () -> Unit) {
    if (state.pending == 0 && state.syncError == null) return
    StudyPanel(color = StudyColor.WarningTint, border = StudyColor.Warning) {
        if (state.pending > 0) StudyText(stringResource(R.string.srs_pending, state.pending), weight = FontWeight.Bold)
        state.syncError?.let { StudyText(it, size = 14, lineHeight = 20) }
        if (state.syncing) StudyText(stringResource(R.string.srs_syncing), color = StudyColor.Muted)
        else if (state.pending > 0) StudyButton(stringResource(R.string.srs_sync), onSync, background = StudyColor.Surface, foreground = StudyColor.Heading)
    }
}

private fun formatDue(instant: String): String = runCatching {
    dueFormat.format(Instant.parse(instant).atZone(ZoneId.systemDefault()))
}.getOrDefault(instant)

/** REVIEW-02/03/06/08: one card at a time; flipping is local, a rating is queued then sent. */
@Composable
internal fun FlashcardSessionRoute(viewModel: ReviewViewModel, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var audioError by remember { mutableStateOf(false) }
    val play = rememberRemoteAudio(onError = { audioError = true })
    LaunchedEffect(state.finished) { if (state.finished) actions.replace(ReviewRoutes.ReviewResult) }
    val card = state.current
    val lexeme = card?.let { state.contents[it.lexemeId] }
    StudyScreen(footer = if (lexeme == null) null else ({
        if (!state.flipped) StudyButton(stringResource(R.string.srs_flip), viewModel::flip)
        else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyText(stringResource(R.string.srs_how_well), weight = FontWeight.Bold, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RateButton(R.string.srs_rate_again, 1, viewModel::rate, Modifier.weight(1f))
                RateButton(R.string.srs_rate_hard, 3, viewModel::rate, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RateButton(R.string.srs_rate_good, 4, viewModel::rate, Modifier.weight(1f))
                RateButton(R.string.srs_rate_easy, 5, viewModel::rate, Modifier.weight(1f))
            }
        }
    })) {
        V2TopBar(stringResource(if (state.languageCode == "en") R.string.srs_context_en else R.string.srs_context_zh),
            if (card == null) stringResource(R.string.srs_title) else stringResource(R.string.srs_card_progress, state.index + 1, state.queue.size), actions.back)
        if (card == null) {
            when {
                state.loading -> RequestStatus(true, null, "", {}, loadingMessage = stringResource(R.string.srs_loading))
                state.error != null -> RequestStatus(false, state.error, stringResource(R.string.remote_retry), { viewModel.load(force = true) })
                state.empty -> StudyText(stringResource(R.string.srs_empty), weight = FontWeight.Bold)
                !state.finished -> StudyText(stringResource(R.string.srs_no_session), color = StudyColor.Muted)
            }
            return@StudyScreen
        }
        StudyProgress(state.index.toFloat() / state.queue.size.coerceAtLeast(1))
        val contentError = state.contentErrors[card.lexemeId]
        when {
            lexeme != null && !state.flipped -> StudyPanel(Modifier.heightIn(min = 220.dp), color = StudyColor.Highlight, onClick = viewModel::flip) {
                StudyText(lexeme.text, size = 40, lineHeight = 52, weight = FontWeight.Bold, color = StudyColor.Heading,
                    align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                StudyText(stringResource(R.string.srs_front_hint), color = StudyColor.Muted, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            lexeme != null -> LexemeDetails(lexeme, onPlay = { audioError = false; play(it) })
            contentError != null -> RequestStatus(false, contentError, stringResource(R.string.remote_retry), { viewModel.retryContent(card.lexemeId) })
            else -> RequestStatus(true, null, "", {}, loadingMessage = stringResource(R.string.srs_content_loading))
        }
        SyncStatus(state, viewModel::sync)
        OperationStatus(if (audioError) stringResource(R.string.dict_audio_error) else null, null)
    }
}

@Composable
private fun RateButton(label: Int, rating: Int, onRate: (Int) -> Unit, modifier: Modifier) {
    StudyButton(stringResource(label), { onRate(rating) }, modifier,
        background = if (rating < 3) StudyColor.Surface else StudyColor.Primary,
        foreground = if (rating < 3) StudyColor.Heading else StudyColor.OnPrimary)
}

/** REVIEW-04: summary of the sitting; unsynced ratings stay visible until the backend confirms them. */
@Composable
internal fun ReviewResultRoute(viewModel: ReviewViewModel, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StudyScreen(footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.dueCount > state.reviewed) StudyButton(stringResource(R.string.srs_continue), {
                viewModel.load(force = true)
                actions.replace(flashcardRoute(state.languageCode))
            })
            StudyButton(stringResource(R.string.srs_back_home), actions.back, background = StudyColor.Surface, foreground = StudyColor.Heading)
        }
    }) {
        StudyHeader(stringResource(if (state.languageCode == "en") R.string.srs_context_en else R.string.srs_context_zh),
            stringResource(R.string.srs_result_title), stringResource(R.string.srs_result_summary, state.reviewed, state.remembered))
        SyncStatus(state, viewModel::sync)
        OperationStatus(null, state.message)
    }
}
