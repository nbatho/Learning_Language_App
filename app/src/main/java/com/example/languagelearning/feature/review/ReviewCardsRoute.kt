package com.example.languagelearning.feature.review

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
import com.example.languagelearning.domain.model.Lexeme
import com.example.languagelearning.domain.model.ReviewCard
import com.example.languagelearning.domain.model.ReviewCardState
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes
import com.example.languagelearning.feature.lookup.wordRoute
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.format.DateTimeFormatter

private val cardDueFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ReviewCardsRoute(viewModel: ReviewCardsViewModel, actions: ScreenActions, review: ReviewViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val schedule by review.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, viewModel, state.languageCode, state.courseId) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) { viewModel.load(force = true) }
    }
    val english = state.languageCode == "en"
    val summary = schedule.takeIf { it.loaded && it.languageCode == state.languageCode &&
        it.filterCourseId == state.courseId && it.filter.topic == null }
    val total = state.totalCount ?: summary?.savedCount
    val due = state.dueCount ?: summary?.dueCount
    StudyScreen(topPadding = 12, gap = 12) {
        V2TopBar(stringResource(R.string.v2_review_07_001), stringResource(R.string.v2_review_07_002), actions.back) {
            total?.let { V2Pill(stringResource(R.string.srs_tab_card_count, it), "71f6a.svg") }
        }
        FlowRow(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            V2Chip(countedLabel(R.string.srs_cards_all, total), state.filter == null && !state.newOnly) { viewModel.select(null) }
            V2Chip(countedLabel(R.string.srs_cards_due_filter, due), state.filter == ReviewCardState.DUE && !state.newOnly) {
                viewModel.select(ReviewCardState.DUE)
            }
            V2Chip(countedLabel(R.string.srs_cards_new, state.newCount), state.newOnly) {
                viewModel.select(ReviewCardState.LEARNING, newOnly = true)
            }
        }
        RequestStatus(state.loading, state.error, stringResource(R.string.remote_retry), { viewModel.load(force = true) },
            loadingMessage = stringResource(R.string.srs_loading))
        OperationStatus(null, state.message)
        if (state.empty) StudyText(stringResource(if (state.filter == null) R.string.srs_cards_empty else R.string.srs_cards_empty_filter),
            color = StudyColor.Muted)
        state.cards.forEach { card ->
            CardRow(card, deleting = state.deleting == card.id, onOpen = { lexeme -> actions.navigate(wordRoute(lexeme)) },
                onDelete = { viewModel.askDelete(card) })
        }
        if (state.loadingMore) RequestStatus(true, null, "", {}, loadingMessage = stringResource(R.string.srs_loading))
        if (state.nextCursor != null && !state.loading && state.error == null) {
            LoadMoreOnVisible(!state.loadingMore, viewModel::loadMore)
        }
        V2ActionRow(stringResource(R.string.v2_review_07_019), stringResource(R.string.v2_review_07_020), "e477b.svg",
            { actions.navigate(if (english) LookupRoutes.LookupHomeEnglish else LookupRoutes.LookupHomeChinese) },
            insetBorder = true)
    }
    state.confirmDelete?.let { card ->
        AlertDialog(onDismissRequest = viewModel::cancelDelete,
            title = { Text(stringResource(R.string.srs_cards_delete_title, card.lexeme?.text.orEmpty())) },
            text = { Text(stringResource(R.string.srs_cards_delete_body)) },
            confirmButton = { TextButton(onClick = viewModel::confirmDelete) { Text(stringResource(R.string.srs_cards_delete)) } },
            dismissButton = { TextButton(onClick = viewModel::cancelDelete) { Text(stringResource(R.string.srs_cards_keep)) } })
    }
}

@Composable
private fun countedLabel(label: Int, count: Int?): String {
    val title = stringResource(label)
    return if (count == null) title else stringResource(R.string.srs_cards_filter_count, title, count)
}

@Composable
private fun CardRow(card: ReviewCard, deleting: Boolean, onOpen: (Lexeme) -> Unit,
    onDelete: () -> Unit) {
    val lexeme = card.lexeme
    val due = runCatching { Instant.parse(card.dueAt) }.getOrNull()
    val zone = ZoneId.systemDefault()
    val date = due?.atZone(zone)?.toLocalDate()
    val days = date?.let { ChronoUnit.DAYS.between(LocalDate.now(zone), it) }
    val timing = when {
        deleting -> stringResource(R.string.srs_cards_deleting)
        card.version == 1 -> stringResource(R.string.v2_review_02_004)
        due != null && !due.isAfter(Instant.now()) -> stringResource(R.string.srs_cards_due_now)
        days == 1L -> stringResource(R.string.srs_cards_due_tomorrow)
        days != null && days in 2L..7L -> stringResource(R.string.srs_cards_due_in_days, days.toInt())
        else -> stringResource(R.string.srs_cards_due, date?.format(cardDueFormat) ?: card.dueAt)
    }
    V2WordRow(lexeme?.text ?: stringResource(R.string.srs_cards_unavailable), lexeme?.pronunciation,
        listOfNotNull(lexeme?.meanings?.firstOrNull()?.gloss, timing).joinToString(" · "),
        onClick = lexeme?.let { { onOpen(it) } }, longClickLabel = stringResource(R.string.srs_cards_delete),
        onLongClick = if (deleting) null else onDelete)
}
