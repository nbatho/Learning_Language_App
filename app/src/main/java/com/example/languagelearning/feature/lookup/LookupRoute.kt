package com.example.languagelearning.feature.lookup

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.TextButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.Lexeme
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes

internal fun wordRoute(lexeme: Lexeme): String {
    val route = if (lexeme.languageCode == "en") LookupRoutes.WordEnglish else LookupRoutes.WordChinese
    return "$route?lexemeId=${android.net.Uri.encode(lexeme.id)}"
}

/** LOOKUP-01/11 and the results routes: one search screen driven by [LookupViewModel]. */
@Composable
internal fun LookupSearchRoute(viewModel: LookupViewModel, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val english = state.languageCode == "en"
    StudyScreen {
        StudyHeader(stringResource(if (english) R.string.dict_context_en else R.string.dict_context_zh),
            stringResource(R.string.dict_title), stringResource(R.string.dict_subtitle))
        StudyField(stringResource(R.string.dict_search_label),
            stringResource(if (english) R.string.dict_search_hint_en else R.string.dict_search_hint_zh), "",
            state.query, viewModel::changeQuery, imeAction = ImeAction.Search, onImeAction = viewModel::submit,
            trailing = if (state.query.isEmpty()) null else ({
                val label = stringResource(R.string.dict_clear_query)
                IconButton({ viewModel.changeQuery("") }, Modifier.semantics { contentDescription = label }) {
                    StudyText("✕", size = 18, color = StudyColor.Heading)
                }
            }))
        val query = state.query.trim()
        if (query.isEmpty()) {
            RecentSearches(state.history.take(5), viewModel::searchAgain) { actions.navigate(LookupRoutes.SearchHistoryAvailable) }
            V2ActionRow(stringResource(R.string.dict_topics), stringResource(R.string.dict_topics_description), "87bd7.svg",
                { actions.navigate(com.example.languagelearning.feature.practice.navigation.PracticeRoutes.TopicVocabulary) })
        } else {
            if (state.searching && state.results.isEmpty()) {
                CircularProgressIndicator()
                StudyText(stringResource(R.string.dict_searching), color = StudyColor.Muted)
            }
            RequestStatus(false, state.searchError, stringResource(R.string.remote_retry), viewModel::retrySearch)
            if (state.notFound) StudyPanel(color = StudyColor.Surface) {
                StudyText(stringResource(R.string.dict_not_found, query), weight = FontWeight.Bold)
                StudyText(stringResource(R.string.dict_not_found_hint), color = StudyColor.Muted)
            }
            if (state.results.isNotEmpty()) {
                StudyText(stringResource(R.string.dict_result_count, state.searchedQuery.orEmpty()), size = 13, color = StudyColor.Muted)
                state.results.forEach { lexeme ->
                    LexemeRow(lexeme) { viewModel.open(lexeme); actions.navigate(wordRoute(lexeme)) }
                }
                if (state.loadingMore) StudyText(stringResource(R.string.dict_loading_more), color = StudyColor.Muted)
                LoadMoreOnVisible(state.nextCursor != null && !state.loadingMore && state.searchError == null, viewModel::loadMore)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecentSearches(recent: List<String>, onSearch: (String) -> Unit, onAll: () -> Unit) {
    if (recent.isEmpty()) return
    StudyText(stringResource(R.string.dict_recent), size = 18, weight = FontWeight.ExtraBold)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        recent.forEach { item -> FilterChip(selected = false, onClick = { onSearch(item) }, label = { StudyText(item, size = 14) }) }
    }
    StudyText(stringResource(R.string.dict_history_local), size = 13, color = StudyColor.Muted)
    StudyNavigationRow(stringResource(R.string.dict_history_all), "", onAll, titleSize = 16)
}

@Composable
internal fun LexemeRow(lexeme: Lexeme, onClick: () -> Unit) {
    StudyPanel(color = StudyColor.Surface, onClick = onClick, gap = 4) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyText(lexeme.text, size = 20, lineHeight = 28, weight = FontWeight.Bold, color = StudyColor.Heading)
            lexeme.pronunciation?.let { StudyText(it, size = 15, color = StudyColor.Muted, modifier = Modifier.alignByBaseline()) }
        }
        lexeme.meanings.firstOrNull()?.let { meaning ->
            StudyText(listOfNotNull(meaning.partOfSpeech, meaning.gloss).joinToString(" · "), size = 14, lineHeight = 20)
        }
    }
}

/** LOOKUP-08 / LOOKUP-HISTORY-EMPTY: device-only search history. */
@Composable
internal fun LookupHistoryRoute(viewModel: LookupViewModel, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    StudyScreen {
        V2TopBar(stringResource(R.string.dict_title), stringResource(R.string.dict_history_title), actions.back)
        StudyText(stringResource(R.string.dict_history_local), color = StudyColor.Muted)
        if (state.history.isEmpty()) StudyPanel(color = StudyColor.Surface) {
            StudyText(stringResource(R.string.dict_history_empty), weight = FontWeight.Bold)
        }
        state.history.forEach { item ->
            val removeLabel = stringResource(R.string.dict_history_remove, item)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    StudyNavigationRow(item, "", { viewModel.searchAgain(item); actions.replace(LookupRoutes.HistoryResults) }, titleSize = 16)
                }
                TextButton({ viewModel.removeFromHistory(item) }, Modifier.semantics { contentDescription = removeLabel }) {
                    StudyText("✕", size = 18, color = StudyColor.Muted)
                }
            }
        }
        if (state.history.isNotEmpty()) StudyButton(stringResource(R.string.dict_history_clear), { confirmClear = true },
            background = StudyColor.Surface, foreground = StudyColor.Heading)
    }
    if (confirmClear) AlertDialog(onDismissRequest = { confirmClear = false },
        title = { StudyText(stringResource(R.string.dict_history_clear)) },
        text = { StudyText(stringResource(R.string.dict_history_clear_note)) },
        confirmButton = { TextButton({ confirmClear = false; viewModel.clearHistory() }) { StudyText(stringResource(R.string.dict_history_clear)) } },
        dismissButton = { TextButton({ confirmClear = false }) { StudyText(stringResource(android.R.string.cancel)) } })
}

/** LOOKUP-03/12: entry details; the search result already carries every field. */
@Composable
internal fun WordDetailsRoute(viewModel: LookupViewModel, actions: ScreenActions,
    courseId: String? = null, reviewEnabled: Boolean = false, lexemeId: String? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel, lexemeId, state.languageCode) { lexemeId?.let(viewModel::openById) }
    val lexeme = state.selected.takeIf { lexemeId != null && lexemeId.equals(it?.id, ignoreCase = true) }
    var audioError by remember(lexemeId) { mutableStateOf(false) }
    val play = rememberRemoteAudio(onError = { audioError = true })
    StudyScreen(footer = if (!reviewEnabled || lexeme == null) null else ({
        StudyButton(stringResource(if (state.addingWord) R.string.dict_adding_word_review else R.string.dict_add_word_review),
            { viewModel.addWordToReview(courseId) }, enabled = !state.addingWord)
    })) {
        V2TopBar(stringResource(R.string.dict_title), stringResource(R.string.dict_word_title), actions.back)
        RequestStatus(state.detailLoading, state.detailError, stringResource(R.string.remote_retry),
            { lexemeId?.let(viewModel::openById) })
        if (lexeme == null && !state.detailLoading && state.detailError == null) {
            StudyText(stringResource(R.string.dict_no_word), color = StudyColor.Muted)
        }
        lexeme?.let { LexemeDetails(it, onPlay = { url -> audioError = false; play(url) }) }
        OperationStatus(state.wordError, state.wordMessage)
        OperationStatus(if (audioError) stringResource(R.string.dict_audio_error) else null, null)
    }
}

@Composable
internal fun LexemeDetails(lexeme: Lexeme, onPlay: (String) -> Unit) {
    StudyPanel(color = StudyColor.Highlight, gap = 4) {
        StudyText(lexeme.text, size = 36, lineHeight = 44, weight = FontWeight.Bold, color = StudyColor.Heading)
        lexeme.pronunciation?.let { StudyText(it, size = 18, lineHeight = 24, color = StudyColor.Heading) }
        if (lexeme.traditional.isNotEmpty()) StudyText(stringResource(R.string.dict_traditional, lexeme.traditional.joinToString(", ")),
            size = 14, color = StudyColor.Muted)
    }
    lexeme.audioUrl?.let { url -> StudyButton(stringResource(R.string.dict_play), { onPlay(url) },
        background = StudyColor.Surface, foreground = StudyColor.Heading) }
    StudyText(stringResource(R.string.dict_meanings), size = 18, weight = FontWeight.ExtraBold)
    lexeme.meanings.forEachIndexed { index, meaning ->
        StudyPanel(color = StudyColor.Surface, gap = 6) {
            StudyText("${index + 1}. " + listOfNotNull(meaning.partOfSpeech, meaning.gloss).joinToString(" · "), weight = FontWeight.Bold)
            meaning.examples.orEmpty().forEach { example -> StudyText("• $example", size = 14, lineHeight = 20, color = StudyColor.Muted) }
        }
    }
}
