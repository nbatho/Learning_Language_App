package com.example.languagelearning.feature.review

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.ReviewCard
import com.example.languagelearning.domain.model.ReviewCardState
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val cardDueFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy")

/** REVIEW-05/07: the learner's cards with state filters; deleting asks first and drops the card's history. */
@Composable
internal fun ReviewCardsRoute(viewModel: ReviewCardsViewModel, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, viewModel, state.languageCode, state.courseId) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) { viewModel.load(force = true) }
    }
    StudyScreen {
        V2TopBar(stringResource(if (state.languageCode == "en") R.string.srs_context_en else R.string.srs_context_zh),
            stringResource(R.string.srs_cards_title), actions.back)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = state.filter == null, onClick = { viewModel.select(null) },
                label = { StudyText(stringResource(R.string.srs_cards_all), size = 14) })
            ReviewCardState.entries.forEach { filter ->
                FilterChip(selected = state.filter == filter, onClick = { viewModel.select(filter) },
                    label = { StudyText(stringResource(filterLabel(filter)), size = 14) })
            }
        }
        RequestStatus(state.loading, state.error, stringResource(R.string.remote_retry), { viewModel.load(force = true) },
            loadingMessage = stringResource(R.string.srs_loading))
        OperationStatus(null, state.message)
        if (state.empty) StudyText(stringResource(if (state.filter == null) R.string.srs_cards_empty else R.string.srs_cards_empty_filter),
            color = StudyColor.Muted)
        state.cards.forEach { card -> CardRow(card, deleting = state.deleting == card.id, onDelete = { viewModel.askDelete(card) }) }
        if (state.loadingMore) RequestStatus(true, null, "", {}, loadingMessage = stringResource(R.string.srs_loading))
        LoadMoreOnVisible(state.nextCursor != null && !state.loadingMore && state.error == null, viewModel::loadMore)
    }
    state.confirmDelete?.let { card ->
        AlertDialog(onDismissRequest = viewModel::cancelDelete,
            title = { Text(stringResource(R.string.srs_cards_delete_title, card.lexeme?.text ?: "")) },
            text = { Text(stringResource(R.string.srs_cards_delete_body)) },
            confirmButton = { TextButton(onClick = viewModel::confirmDelete) { Text(stringResource(R.string.srs_cards_delete)) } },
            dismissButton = { TextButton(onClick = viewModel::cancelDelete) { Text(stringResource(R.string.srs_cards_keep)) } })
    }
}

@Composable
private fun CardRow(card: ReviewCard, deleting: Boolean, onDelete: () -> Unit) {
    val lexeme = card.lexeme
    StudyPanel(color = StudyColor.Surface, border = StudyColor.Border) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                StudyText(lexeme?.text ?: stringResource(R.string.srs_cards_unavailable), size = 20, weight = FontWeight.ExtraBold,
                    color = StudyColor.Heading)
                lexeme?.pronunciation?.let { StudyText(it, size = 14, color = StudyColor.Muted) }
                lexeme?.meanings?.firstOrNull()?.gloss?.let { StudyText(it, size = 14, lineHeight = 20) }
                StudyText(stringResource(if (card.mastered) R.string.srs_cards_mastered_due else R.string.srs_cards_due, formatDay(card.dueAt)),
                    size = 13, color = StudyColor.Muted)
            }
            TextButton(onClick = onDelete, enabled = !deleting) {
                StudyText(stringResource(if (deleting) R.string.srs_cards_deleting else R.string.srs_cards_delete), size = 14,
                    weight = FontWeight.Bold, color = StudyColor.Error)
            }
        }
    }
}

private fun filterLabel(filter: ReviewCardState) = when (filter) {
    ReviewCardState.DUE -> R.string.srs_cards_due_filter
    ReviewCardState.LEARNING -> R.string.srs_cards_learning
    ReviewCardState.MASTERED -> R.string.srs_cards_mastered
}

private fun formatDay(instant: String): String = runCatching {
    cardDueFormat.format(Instant.parse(instant).atZone(ZoneId.systemDefault()))
}.getOrDefault(instant)
