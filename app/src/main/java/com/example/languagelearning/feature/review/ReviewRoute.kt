package com.example.languagelearning.feature.review

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.feature.review.navigation.ReviewRoutes
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal fun flashcardRoute(languageCode: String) = if (languageCode == "en") ReviewRoutes.FlashcardFrontEnglish else ReviewRoutes.FlashcardFrontChinese

private val dueFormat = DateTimeFormatter.ofPattern("HH:mm dd/MM")

/** REVIEW-01/09: what is due and any unsynced ratings. */
@Composable
internal fun ReviewHomeRoute(viewModel: ReviewViewModel, actions: ScreenActions,
    vocabularyEnabled: Boolean, gamesEnabled: Boolean, grammarEnabled: Boolean) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, viewModel, state.languageCode, state.courseId) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) { viewModel.load(force = true) }
    }
    ReviewTab(state, actions, vocabularyEnabled, gamesEnabled, grammarEnabled, onRetry = { viewModel.load(force = true) },
        onSync = viewModel::sync)
}

@Composable
internal fun SyncStatus(state: ReviewUiState, onSync: () -> Unit) {
    if (state.pending == 0 && state.syncError == null) return
    StudyPanel(color = StudyColor.WarningTint, border = StudyColor.Warning) {
        if (state.pending > 0) StudyText(stringResource(R.string.srs_pending, state.pending), weight = FontWeight.Bold)
        state.syncError?.let { StudyText(it, size = 14, lineHeight = 20) }
        if (state.syncing) StudyText(stringResource(R.string.srs_syncing), color = StudyColor.Muted)
        else if (state.pending > 0) StudyButton(stringResource(R.string.srs_sync), onSync, background = StudyColor.Surface, foreground = StudyColor.Heading)
    }
}

internal fun formatDue(instant: String): String = runCatching {
    dueFormat.format(Instant.parse(instant).atZone(ZoneId.systemDefault()))
}.getOrDefault(instant)

/** REVIEW-02/03/06/08: a rating is saved locally before it is sent. */
@Composable
internal fun FlashcardSessionRoute(viewModel: ReviewViewModel, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val card = state.current
    var audioError by remember(card?.id) { mutableStateOf(false) }
    val play = rememberRemoteAudio(onError = { audioError = true })
    LaunchedEffect(card?.id) { viewModel.markSessionStarted() }
    LaunchedEffect(state.finished) { if (state.finished) actions.replace(ReviewRoutes.ReviewResult) }
    val lexeme = card?.let { state.contents[it.lexemeId] }
    val english = (if (state.singleCardSession) lexeme?.languageCode else state.languageCode) == "en"
    val newCards = remember(state.queue) { state.queue.count { it.version == 1 } }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val frontHeight = (maxHeight.value.toInt() - 238).coerceIn(270, if (english) 400 else 538)
        StudyScreen(topPadding = 12, footer = if (lexeme == null) null else ({
            if (!state.flipped) StudyButton(stringResource(R.string.srs_flip), viewModel::flip)
            else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StudyText(stringResource(if (english) R.string.v2_review_08_013 else R.string.v2_review_03_013),
                    size = 14, lineHeight = 20, weight = FontWeight.ExtraBold, align = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(), color = StudyColor.Heading)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    reviewRatings.forEach { option -> RateButton(option, viewModel::rate, Modifier.weight(1f)) }
                }
            }
        })) {
            V2TopBar(stringResource(if (english) R.string.v2_review_06_001 else R.string.v2_review_02_001),
                if (card == null) stringResource(R.string.srs_title)
                else stringResource(R.string.srs_card_progress, state.index + 1, state.queue.size), actions.back) {
                if (card != null) V2Pill(stringResource(R.string.srs_session_breakdown, state.queue.size - newCards, newCards), "71f6a.svg")
            }
            if (card == null) {
                when {
                    state.loading -> RequestStatus(true, null, "", {}, loadingMessage = stringResource(R.string.srs_loading))
                    state.error != null -> RequestStatus(false, state.error, stringResource(R.string.remote_retry), { viewModel.load(force = true) })
                    state.empty -> StudyText(stringResource(R.string.srs_empty), weight = FontWeight.Bold)
                    !state.finished -> StudyText(stringResource(R.string.srs_no_session), color = StudyColor.Muted)
                }
                return@StudyScreen
            }
            StudyProgress((state.index + 1).toFloat() / state.queue.size)
            val contentError = state.contentErrors[card.lexemeId]
            when {
                lexeme != null -> {
                    V2WordCard(lexeme, stringResource(if (card.version == 1) R.string.v2_review_02_004 else R.string.srs_session_review),
                        front = !state.flipped, minHeight = if (state.flipped) 413 else frontHeight,
                        onPlay = { audioError = false; play(it) }, onFlip = if (state.flipped) null else viewModel::flip)
                    if (!state.flipped) Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        V2Asset(if (english) "d3de4.svg" else "f3be0.svg", Modifier.size(if (english) 16.dp else 18.dp))
                        StudyText(stringResource(R.string.v2_review_02_009), size = 12, lineHeight = 17, color = StudyColor.Muted)
                    }
                }
                contentError != null -> RequestStatus(false, contentError, stringResource(R.string.remote_retry), { viewModel.retryContent(card.lexemeId) })
                else -> RequestStatus(true, null, "", {}, loadingMessage = stringResource(R.string.srs_content_loading))
            }
            SyncStatus(state, viewModel::sync)
            OperationStatus(if (audioError) stringResource(R.string.dict_audio_error) else null, null)
        }
    }
}

private data class ReviewRating(
    val rating: Int, val label: Int, val description: Int, val tint: StudyColor, val edge: StudyColor, val ink: StudyColor,
)

private val reviewRatings = listOf(
    ReviewRating(1, R.string.v2_review_03_014, R.string.srs_rating_forgot, StudyColor.DangerTint, StudyColor.Error, StudyColor.Error),
    ReviewRating(3, R.string.v2_review_03_016, R.string.srs_rating_slow, StudyColor.WarningTint, StudyColor.Warning, StudyColor.Warning),
    ReviewRating(4, R.string.v2_review_03_018, R.string.srs_rating_remembered, StudyColor.Highlight, StudyColor.PrimaryEdge, StudyColor.Heading),
    ReviewRating(5, R.string.v2_review_03_020, R.string.srs_rating_instant, StudyColor.BlueTint, StudyColor.Blue, StudyColor.BlueInk),
)

@Composable
private fun RateButton(option: ReviewRating, onRate: (Int) -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(16.dp)
    StudyPanel(modifier.clip(shape).background(option.edge.resolve()).padding(bottom = 2.dp).heightIn(min = 60.dp),
        color = option.tint, border = option.edge, horizontalPadding = 4, verticalPadding = 10, gap = 0,
        onClick = { onRate(option.rating) }, verticalAlignment = Alignment.CenterVertically) {
        StudyText(stringResource(option.label), Modifier.fillMaxWidth(), size = 15, lineHeight = 20,
            weight = FontWeight.ExtraBold, color = option.ink, align = TextAlign.Center)
        StudyText(stringResource(option.description), Modifier.fillMaxWidth(), size = 12, lineHeight = 16,
            weight = FontWeight.Bold, color = option.ink, align = TextAlign.Center)
    }
}

/** REVIEW-04: summary using the current sitting's recorded ratings. */
@Composable
internal fun ReviewResultRoute(viewModel: ReviewViewModel, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val minutes = state.elapsedMillis / 60_000
    val seconds = state.elapsedMillis / 1_000
    val nextDue = state.nextDueAt?.takeIf { runCatching { Instant.parse(it).isAfter(Instant.now()) }.getOrDefault(false) }
    StudyScreen(topPadding = 28, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(R.string.v2_review_04_017), {
                if (state.singleCardSession) actions.replace(ReviewRoutes.ReviewHome) else actions.back()
            })
            if (!state.singleCardSession && state.dueCount > state.reviewed) StudyButton(stringResource(R.string.srs_continue), {
                viewModel.load(force = true)
                actions.replace(flashcardRoute(state.languageCode))
            }, background = StudyColor.Surface, border = StudyColor.Outline)
        }
    }) {
        Box(Modifier.align(Alignment.CenterHorizontally).size(96.dp)
            .background(StudyColor.Highlight.resolve(), CircleShape), contentAlignment = Alignment.Center) {
            V2Asset("e6f8f.svg", Modifier.size(48.dp))
        }
        StudyText(stringResource(R.string.srs_session_completed, state.reviewed), Modifier.fillMaxWidth(), size = 28, lineHeight = 36,
            weight = FontWeight.ExtraBold, color = StudyColor.Heading, align = TextAlign.Center)
        if (state.reviewed > 0 && state.pending == 0 && state.syncError == null) {
            StudyText(stringResource(R.string.v2_review_04_002), Modifier.fillMaxWidth(), size = 15, lineHeight = 21,
                color = StudyColor.Muted, align = TextAlign.Center)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            V2StatTile("${state.remembered} / ${state.reviewed}", stringResource(R.string.v2_review_04_004),
                "b7cee.svg", Modifier.weight(1f))
            V2StatTile(if (minutes > 0) stringResource(R.string.srs_session_minutes, minutes.toInt())
                else stringResource(R.string.srs_session_seconds, seconds.toInt()), stringResource(R.string.v2_review_04_006),
                "76bb3.svg", Modifier.weight(1f))
        }
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, gap = 10) {
            StudyText(stringResource(R.string.v2_review_04_007), size = 15, lineHeight = 20,
                weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            val maxCount = state.ratings.values.maxOrNull()?.coerceAtLeast(1) ?: 1
            reviewRatings.forEach { option ->
                val count = state.ratings[option.rating] ?: 0
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    StudyText(stringResource(option.label), Modifier.widthIn(min = 56.dp), size = 13, lineHeight = 18, weight = FontWeight.Bold)
                    Box(Modifier.weight(1f).height(10.dp).background(StudyColor.Track.resolve(), CircleShape)) {
                        if (count > 0) Box(Modifier.fillMaxWidth(count.toFloat() / maxCount).fillMaxHeight()
                            .background(option.edge.resolve(), CircleShape))
                    }
                    StudyText(count.toString(), size = 14, lineHeight = 20, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                }
            }
        }
        if (nextDue != null) {
            Row(Modifier.fillMaxWidth().background(StudyColor.Track.resolve(), RoundedCornerShape(12.dp)).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                V2Asset("614e9.svg", Modifier.size(20.dp))
                StudyText(stringResource(R.string.srs_tab_done_next_due, formatDue(nextDue)), size = 14, lineHeight = 20,
                    weight = FontWeight.Bold, color = StudyColor.Heading)
            }
        }
        SyncStatus(state, viewModel::sync)
        OperationStatus(null, state.message)
    }
}
