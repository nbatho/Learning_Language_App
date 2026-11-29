package com.example.languagelearning.feature.lookup

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.Lexeme
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val historyDateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val historyTimeFormat = DateTimeFormatter.ofPattern("HH:mm")

internal fun wordRoute(lexeme: Lexeme): String {
    val route = if (lexeme.languageCode == "en") LookupRoutes.WordEnglish else LookupRoutes.WordChinese
    return "$route?lexemeId=${android.net.Uri.encode(lexeme.id)}"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LookupSearchRoute(viewModel: LookupViewModel, actions: ScreenActions, results: Boolean,
    fromHistory: Boolean = false, reviewEnabled: Boolean = false, courseId: String? = null,
    learningLanguage: String = "zh", ocrEnabled: Boolean = false) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val english = state.languageCode == "en"
    val focus = LocalFocusManager.current
    var voiceUnavailable by remember { mutableStateOf(false) }
    val submit: () -> Unit = {
        if (viewModel.state.value.query.isNotBlank()) {
            focus.clearFocus()
            viewModel.submit()
            if (!results) actions.navigate(LookupRoutes.LookupResults)
        }
    }
    val speech = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let {
                viewModel.changeQuery(it)
                submit()
            }
        }
    }
    val open: (Lexeme) -> Unit = { lexeme ->
        viewModel.open(lexeme)
        actions.navigate(wordRoute(lexeme))
    }
    val suggestions = state.results.takeIf { state.searchedQuery == state.query.trim() }.orEmpty()
    val query = state.query.trim()
    val (literalMatches, remainingMatches) = suggestions.partition {
        it.text.equals(query, ignoreCase = true) || it.pronunciation.equals(query, ignoreCase = true)
    }
    val matches = literalMatches.ifEmpty { suggestions }
    val related = remainingMatches.takeUnless { literalMatches.isEmpty() }.orEmpty()
    val historyMatch = suggestions.singleOrNull()?.takeIf { fromHistory && state.nextCursor == null }
    HandleAddedWord(state, viewModel, actions)
    if (historyMatch != null) {
        HistoryWordScreen(historyMatch, actions)
        return
    }
    if (results && state.notFound) {
        LookupNotFound(state.query.trim(), actions.back)
        return
    }
    val showVoice = !results && !english && state.history.isNotEmpty()
    StudyScreen(topPadding = if (results) 12 else 16, footer = if (results) null else ({
        StudyButton(stringResource(R.string.v2_lookup_11_017), submit, enabled = state.query.isNotBlank())
    })) {
        if (results) {
            V2TopBar(stringResource(if (fromHistory) R.string.dict_history_title else R.string.v2_lookup_02_001),
                stringResource(R.string.v2_lookup_02_002), actions.back) {
                if (suggestions.isNotEmpty() && state.nextCursor == null) {
                    V2Pill(stringResource(R.string.dict_results_count, matches.size), "f3281.svg")
                }
            }
        } else {
            StudyHeader(stringResource(if (english) R.string.v2_lookup_11_001 else R.string.v2_lookup_01_001),
                stringResource(if (english) R.string.v2_lookup_11_002 else R.string.v2_lookup_01_002),
                stringResource(if (english) R.string.v2_lookup_11_003 else R.string.dict_lookup_intro))
            FlowRow(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                V2Chip(stringResource(R.string.v2_lookup_01_004), !english) { viewModel.selectLanguage("zh") }
                V2Chip(stringResource(R.string.v2_lookup_01_005), english) { viewModel.selectLanguage("en") }
            }
        }
        StudyField(stringResource(R.string.v2_lookup_11_006),
            stringResource(when {
                english -> R.string.dict_search_hint_en
                showVoice -> R.string.v2_lookup_01_006
                else -> R.string.v2_lookup_history_empty_005
            }),
            if (results || showVoice) "" else stringResource(if (english) R.string.v2_lookup_11_008 else R.string.v2_lookup_01_006),
            state.query, viewModel::changeQuery, imeAction = ImeAction.Search, onImeAction = submit,
            showLabel = !showVoice, fieldBorder = StudyColor.Border, useV2Border = true,
            radius = 12,
            leading = if (!showVoice) null else ({
                V2Asset("ce83c.svg", Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
            }),
            trailing = when {
                state.query.isNotEmpty() -> ({
                    val label = stringResource(R.string.dict_clear_query)
                    IconButton({ viewModel.changeQuery("") }, Modifier.semantics { contentDescription = label }) {
                        StudyText("✕", size = 18, color = StudyColor.Heading)
                    }
                })
                showVoice -> ({
                    val label = stringResource(R.string.v2_action_voice)
                    Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(StudyColor.Track.resolve())
                        .semantics { contentDescription = label }.clickable(role = Role.Button) {
                            try {
                                speech.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "zh-CN")
                                })
                            } catch (_: ActivityNotFoundException) {
                                voiceUnavailable = true
                            }
                        }, contentAlignment = Alignment.Center) {
                        V2Asset("ae3f6.svg", Modifier.size(20.dp))
                    }
                })
                else -> null
            })
        if (voiceUnavailable) OperationStatus(stringResource(R.string.dict_voice_unavailable), null)
        if (results) {
            RequestStatus(state.searching && suggestions.isEmpty(), state.searchError,
                stringResource(R.string.remote_retry), viewModel::retrySearch,
                loadingMessage = stringResource(R.string.dict_searching))
            if (suggestions.isNotEmpty()) {
                val label = if (state.nextCursor != null) stringResource(R.string.dict_result_count, query)
                else stringResource(R.string.dict_results_summary, matches.size)
                StudyText(label, size = 14,
                    lineHeight = 20, color = StudyColor.Muted)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    matches.forEach { lexeme -> LexemeRow(lexeme) { open(lexeme) } }
                }
                if (related.isNotEmpty()) {
                    StudyText(stringResource(R.string.v2_lookup_02_010), size = 17, lineHeight = 24,
                        weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        related.forEach { lexeme -> LexemeRow(lexeme) { open(lexeme) } }
                    }
                }
                if (state.loadingMore) StudyText(stringResource(R.string.dict_loading_more), color = StudyColor.Muted)
                LoadMoreOnVisible(state.nextCursor != null && !state.loadingMore && !state.searching && state.searchError == null,
                    viewModel::loadMore)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LookupTool(Modifier.weight(1f), R.string.v2_lookup_01_007, R.string.v2_lookup_01_008,
                    "68681.svg", StudyColor.Highlight, if (ocrEnabled) ({ actions.navigate(LookupRoutes.CameraScan) }) else null)
                LookupTool(Modifier.weight(1f), R.string.v2_lookup_01_009, R.string.v2_lookup_01_010,
                    "b5252.svg", StudyColor.Track, if (ocrEnabled) ({ actions.navigate(LookupRoutes.ChooseImage) }) else null)
            }
            if (state.history.isEmpty()) {
                LookupHistoryEmpty()
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StudyText(stringResource(R.string.dict_recent), Modifier.weight(1f), size = 17,
                        weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                    TextButton({ actions.navigate(LookupRoutes.SearchHistoryAvailable) },
                        contentPadding = PaddingValues(horizontal = 0.dp)) {
                        StudyText(stringResource(R.string.v2_lookup_01_012), size = 14, lineHeight = 20, weight = FontWeight.ExtraBold)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.historyEntries.take(if (english) 1 else 3).forEach { recent ->
                        val query = recent.query
                        val search = { viewModel.searchAgain(query); actions.navigate(LookupRoutes.HistoryResults) }
                        val entry = recent.word
                        if (entry != null) {
                            LookupEntryRow(entry, onAdd = if (!english && reviewEnabled && !state.addingWord) ({
                                viewModel.addWordToReview(entry, courseId.takeIf { entry.languageCode == learningLanguage })
                            }) else null) { open(entry) }
                        } else {
                            V2WordRow(query, null, "", onClick = search, trailing = { V2IconBadge("18217.svg") })
                        }
                    }
                }
                StudyText(stringResource(R.string.dict_history_local), size = 12, lineHeight = 17, color = StudyColor.Muted)
            }
            V2ActionRow(stringResource(R.string.dict_topics), stringResource(R.string.dict_topics_description), "87bd7.svg",
                { actions.navigate(PracticeRoutes.TopicVocabulary) }, insetBorder = true)
            OperationStatus(state.wordError, state.wordMessage.takeIf { state.addedWord == null })
        }
    }
}

@Composable
private fun LookupTool(modifier: Modifier, title: Int, description: Int, asset: String, tone: StudyColor, onClick: (() -> Unit)?) {
    val shape = RoundedCornerShape(16.dp)
    StudyPanel(modifier.clip(shape).background(StudyColor.Border.resolve()).padding(bottom = 2.dp).heightIn(min = 129.dp),
        color = StudyColor.Surface, border = StudyColor.Border,
        horizontalPadding = 14, verticalPadding = 14, gap = 8, onClick = onClick) {
        V2IconBadge(asset, tone)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            StudyText(stringResource(title), size = 16, lineHeight = 22, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            StudyText(stringResource(if (onClick == null) R.string.ocr_disabled else description),
                size = 12, lineHeight = 17, color = StudyColor.Muted)
        }
    }
}

@Composable
private fun LookupHistoryEmpty() {
    StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, horizontalPadding = 18, verticalPadding = 18) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            V2IconBadge("117d6.svg", StudyColor.Track)
            Column {
                StudyText(stringResource(R.string.dict_recent), size = 12, lineHeight = 17, color = StudyColor.Muted)
                StudyText(stringResource(R.string.dict_history_empty_title), size = 17, lineHeight = 23,
                    weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            }
        }
        StudyText(stringResource(R.string.dict_history_empty_hint), size = 14, lineHeight = 20, color = StudyColor.Muted)
    }
}

@Composable
internal fun LexemeRow(lexeme: Lexeme, onClick: () -> Unit) = LookupEntryRow(lexeme, onClick = onClick)

@Composable
private fun LookupEntryRow(lexeme: Lexeme, onAdd: (() -> Unit)? = null, onClick: () -> Unit) {
    val meaning = lexeme.meanings.firstOrNull()
    V2WordRow(lexeme.text, lexeme.pronunciation,
        listOfNotNull(meaning?.gloss, meaning?.partOfSpeech).joinToString(" · "),
        onClick = onClick, trailing = {
            if (onAdd == null) V2IconBadge("18217.svg")
            else {
                val label = stringResource(R.string.dict_add_word_review)
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(StudyColor.Highlight.resolve())
                    .semantics { contentDescription = label }.clickable(role = Role.Button, onClick = onAdd),
                    contentAlignment = Alignment.Center) {
                    V2Asset("e477b.svg", Modifier.size(24.dp))
                }
            }
        })
}

@Composable
internal fun LookupHistoryRoute(viewModel: LookupViewModel, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    var removeQuery by rememberSaveable { mutableStateOf<String?>(null) }
    StudyScreen(topPadding = 12, gap = 12) {
        V2TopBar(stringResource(R.string.dict_title), stringResource(R.string.dict_history_title), actions.back)
        StudyText(stringResource(R.string.dict_history_local), size = 14, lineHeight = 20, color = StudyColor.Muted)
        if (state.historyEntries.isEmpty()) LookupHistoryEmpty()
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val groups = state.historyEntries.groupBy { it.searchedAtMillis?.let(Instant::ofEpochMilli)?.atZone(zone)?.toLocalDate() }
        groups.forEach { (date, entries) ->
            val label = when (date) {
                today -> stringResource(R.string.v2_lookup_08_004)
                today.minusDays(1) -> stringResource(R.string.v2_lookup_08_008)
                null -> stringResource(R.string.dict_recent)
                else -> date.format(historyDateFormat)
            }
            StudyText(label, size = 17, lineHeight = 24, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            entries.forEach { entry ->
                val word = entry.word
                val query = entry.query
                val time = entry.searchedAtMillis?.let { historyTimeFormat.format(Instant.ofEpochMilli(it).atZone(zone)) }
                V2WordRow(word?.text ?: query, word?.pronunciation,
                    listOfNotNull(word?.meanings?.firstOrNull()?.gloss, time).joinToString(" · "),
                    onClick = { viewModel.searchAgain(query); actions.navigate(LookupRoutes.HistoryResults) },
                    longClickLabel = stringResource(R.string.dict_history_remove, query), onLongClick = { removeQuery = query },
                    trailing = { V2IconBadge("18217.svg") })
            }
        }
        if (state.history.isNotEmpty()) {
            V2ActionRow(stringResource(R.string.v2_lookup_08_015), stringResource(R.string.dict_history_clear),
                "1ad5f.svg", { confirmClear = true }, tone = StudyColor.Track, insetBorder = true)
        }
    }
    if (confirmClear) AlertDialog(onDismissRequest = { confirmClear = false },
        title = { StudyText(stringResource(R.string.dict_history_clear)) },
        text = { StudyText(stringResource(R.string.dict_history_clear_note)) },
        confirmButton = { TextButton({ confirmClear = false; viewModel.clearHistory() }) { StudyText(stringResource(R.string.dict_history_clear)) } },
        dismissButton = { TextButton({ confirmClear = false }) { StudyText(stringResource(android.R.string.cancel)) } })
    removeQuery?.let { query ->
        AlertDialog(onDismissRequest = { removeQuery = null },
            title = { StudyText(stringResource(R.string.dict_history_remove, query)) },
            confirmButton = { TextButton({ viewModel.removeFromHistory(query); removeQuery = null }) { StudyText(stringResource(R.string.srs_cards_delete)) } },
            dismissButton = { TextButton({ removeQuery = null }) { StudyText(stringResource(android.R.string.cancel)) } })
    }
}

@Composable
internal fun WordDetailsRoute(viewModel: LookupViewModel, actions: ScreenActions,
    courseId: String? = null, reviewEnabled: Boolean = false, lexemeId: String? = null,
    learningLanguage: String = "zh") {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel, lexemeId, state.languageCode) { lexemeId?.let(viewModel::openById) }
    val lexeme = state.selected.takeIf { lexemeId != null && lexemeId.equals(it?.id, ignoreCase = true) }
    val english = lexeme?.languageCode == "en"
    var audioError by remember(lexemeId) { mutableStateOf(false) }
    val play = rememberRemoteAudio(onError = { audioError = true })
    HandleAddedWord(state, viewModel, actions)
    StudyScreen(topPadding = 12, footer = if (!reviewEnabled || lexeme == null) null else ({
        StudyButton(stringResource(when {
            state.addingWord -> R.string.dict_adding_word_review
            english -> R.string.v2_lookup_12_012
            else -> R.string.v2_lookup_03_012
        }), { viewModel.addWordToReview(courseId.takeIf { lexeme.languageCode == learningLanguage }) }, enabled = !state.addingWord)
    })) {
        V2TopBar(stringResource(if (english) R.string.v2_lookup_12_001 else R.string.dict_word_title),
            if (english) lexeme?.text.orEmpty() else stringResource(R.string.v2_lookup_03_002), actions.back)
        RequestStatus(state.detailLoading, state.detailError, stringResource(R.string.remote_retry),
            { lexemeId?.let(viewModel::openById) })
        if (lexeme == null && !state.detailLoading && state.detailError == null) {
            StudyText(stringResource(R.string.dict_no_word), color = StudyColor.Muted)
        }
        lexeme?.let {
            V2WordCard(it, stringResource(if (english) R.string.dict_glossary_en else R.string.dict_glossary_zh),
                front = false, minHeight = 413, onPlay = { url -> audioError = false; play(url) })
        }
        OperationStatus(state.wordError, state.wordMessage.takeIf { state.addedWord == null })
        OperationStatus(if (audioError) stringResource(R.string.dict_audio_error) else null, null)
    }
}

@Composable
private fun HandleAddedWord(state: LookupUiState, viewModel: LookupViewModel, actions: ScreenActions) {
    LaunchedEffect(state.showAddedWord) {
        if (!state.showAddedWord || !viewModel.state.value.showAddedWord) return@LaunchedEffect
        val word = viewModel.state.value.addedWord ?: return@LaunchedEffect
        viewModel.acknowledgeAddedWord()
        actions.navigate(if (word.lexeme.languageCode == "en") LookupRoutes.CardAddedEnglish else LookupRoutes.CardAddedChinese)
    }
}

@Composable
internal fun LookupAddedRoute(viewModel: LookupViewModel, actions: ScreenActions, onReview: ((AddedLookupWord) -> Unit)?) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val word = state.addedWord
    val english = word?.lexeme?.languageCode == "en"
    StudyScreen(centerContent = true, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (word != null && onReview != null) StudyButton(stringResource(R.string.v2_lookup_09_005), { onReview(word) })
            StudyButton(stringResource(R.string.v2_lookup_09_006), actions.back,
                background = StudyColor.Surface, border = StudyColor.Outline)
        }
    }) {
        if (word != null) {
            LookupHero("cdca7.svg", StudyColor.Highlight,
                stringResource(if (english) R.string.v2_lookup_13_001 else R.string.v2_lookup_09_001),
                stringResource(R.string.dict_word_added, word.lexeme.text))
            LookupBanner(if (english) "7775d.svg" else "6c6c4.svg",
                stringResource(if (english) R.string.v2_lookup_13_003 else R.string.v2_lookup_09_003),
                stringResource(if (english) R.string.v2_lookup_13_004 else R.string.v2_lookup_09_004))
        }
    }
}

@Composable
private fun LookupNotFound(query: String, onBack: () -> Unit) {
    StudyScreen(centerContent = true, footer = {
        StudyButton(stringResource(R.string.v2_lookup_10_005), onBack)
    }) {
        LookupHero("96906.svg", StudyColor.Track, stringResource(R.string.v2_lookup_10_001),
            stringResource(R.string.dict_not_found, query))
        LookupBanner("ca6d1.svg", stringResource(R.string.v2_lookup_10_003), stringResource(R.string.dict_not_found_hint))
    }
}

@Composable
private fun LookupHero(asset: String, tone: StudyColor, title: String, description: String) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(96.dp).background(tone.resolve(), CircleShape), contentAlignment = Alignment.Center) {
            V2Asset(asset, Modifier.size(48.dp))
        }
        StudyText(title, size = 26, lineHeight = 34, weight = FontWeight.ExtraBold,
            align = androidx.compose.ui.text.style.TextAlign.Center)
        StudyText(description, size = 15, lineHeight = 21, color = StudyColor.Muted,
            align = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun LookupBanner(asset: String, title: String, description: String) {
    StudyPanel(color = StudyColor.BlueTint, border = StudyColor.Blue, horizontalPadding = 14, verticalPadding = 14) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            V2IconBadge(asset, StudyColor.BlueTint)
            Column(Modifier.weight(1f)) {
                StudyText(title, size = 16, lineHeight = 22, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                StudyText(description, size = 13, lineHeight = 18, color = StudyColor.Muted)
            }
        }
    }
}

@Composable
private fun HistoryWordScreen(lexeme: Lexeme, actions: ScreenActions) {
    var audioError by remember(lexeme.id) { mutableStateOf(false) }
    val play = rememberRemoteAudio(onError = { audioError = true })
    StudyScreen(topPadding = 12, footer = {
        StudyButton(stringResource(R.string.v2_lookup_history_results_013), {
            actions.navigate(if (lexeme.languageCode == "en") LookupRoutes.LookupHomeEnglish else LookupRoutes.LookupHomeChinese)
        })
    }) {
        V2TopBar(stringResource(R.string.v2_lookup_history_results_001),
            stringResource(R.string.v2_lookup_history_results_002), actions.back) {
            V2Pill(stringResource(R.string.v2_lookup_history_results_003), "ba989.svg")
        }
        V2WordCard(lexeme, stringResource(R.string.v2_lookup_history_results_004), front = false,
            minHeight = 413, onPlay = { url -> audioError = false; play(url) })
        OperationStatus(if (audioError) stringResource(R.string.dict_audio_error) else null, null)
    }
}
