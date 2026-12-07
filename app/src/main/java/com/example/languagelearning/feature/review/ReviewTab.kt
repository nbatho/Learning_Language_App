package com.example.languagelearning.feature.review

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.V2ActionRow
import com.example.languagelearning.core.ui.v2.V2Asset
import com.example.languagelearning.core.ui.v2.V2IconBadge
import com.example.languagelearning.domain.model.ReviewDayCount
import com.example.languagelearning.domain.model.ReviewFilter
import com.example.languagelearning.domain.model.ReviewFilterStatus
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes
import com.example.languagelearning.feature.review.navigation.ReviewRoutes

@Composable
internal fun ReviewTab(
    state: ReviewUiState,
    actions: ScreenActions,
    vocabularyEnabled: Boolean,
    gamesEnabled: Boolean,
    grammarEnabled: Boolean,
    onRetry: () -> Unit,
    onSync: () -> Unit,
) {
    val english = state.languageCode == "en"
    val remaining = state.queue.drop(state.index)
    val done = state.filter == ReviewFilter() && state.loaded && state.error == null && state.syncError == null &&
        state.dueCount == 0 && remaining.isEmpty() && state.pending == 0
    StudyScreen(topPadding = if (done) 40 else 16, footer = if (remaining.isEmpty()) null else ({
        StudyButton(stringResource(R.string.srs_tab_start, remaining.size),
            { actions.navigate(flashcardRoute(state.languageCode)) }, enabled = !state.loading)
    })) {
        if (done) {
            ReviewDone(state.nextDueAt)
            if (vocabularyEnabled || gamesEnabled) {
                StudyText(stringResource(R.string.v2_review_empty_003), size = 17, weight = FontWeight.ExtraBold,
                    color = StudyColor.Heading)
            }
            if (vocabularyEnabled) {
                V2ActionRow(stringResource(R.string.v2_review_empty_004), stringResource(R.string.v2_review_empty_005),
                    "87bd7.svg", { actions.navigate(PracticeRoutes.TopicVocabulary) }, insetBorder = true)
            }
            if (gamesEnabled) ReviewGameRow(actions, done = true)
        } else {
            StudyHeader(
                stringResource(if (english) R.string.v2_review_09_001 else R.string.v2_review_01_001),
                stringResource(R.string.v2_review_01_002),
                stringResource(if (english) R.string.v2_review_09_003 else R.string.v2_review_01_003),
            )
        }
        if (state.loading && !state.loaded && !state.savedSummary) {
            StudySkeleton(lines = 2, description = stringResource(R.string.srs_loading))
        }
        RequestStatus(false, state.error, stringResource(R.string.remote_retry), onRetry)
        SyncStatus(state, onSync)
        OperationStatus(null, state.message)
        if (!done && (state.loaded || state.savedSummary)) {
            DueCard(state.dueCount, remaining.size, remaining.count { it.version == 1 }, english)
        }
        if (!english && state.dailyCounts.isNotEmpty()) ReviewWeek(state.dailyCounts)
        if (!done && english && vocabularyEnabled) {
            V2ActionRow(stringResource(R.string.v2_review_09_007), stringResource(R.string.v2_review_09_008),
                "fb509.svg", { actions.navigate(LookupRoutes.LookupHomeEnglish) }, tone = StudyColor.Track,
                insetBorder = true)
        }
        Column(verticalArrangement = Arrangement.spacedBy(if (english) 16.dp else 10.dp)) {
            if (!english) ReviewFilterRow(state.filter, actions, english = false)
            V2ActionRow(stringResource(if (english) R.string.v2_review_09_009 else R.string.v2_review_01_026),
                state.savedCount?.let { stringResource(R.string.srs_tab_saved_cards, it) }
                    ?: stringResource(R.string.srs_manage_cards_description),
                "87bd7.svg", { actions.navigate(ReviewRoutes.ManageCards) }, insetBorder = true)
            // Hidden in the done state: that screen offers what is left to study, and nothing is.
            if (!done && grammarEnabled) {
                V2ActionRow(stringResource(R.string.grammar_retry_title), stringResource(R.string.grammar_retry_description),
                    "87bd7.svg", { actions.navigate(PracticeRoutes.GrammarRetry) }, insetBorder = true)
            }
            if (!done && gamesEnabled) ReviewGameRow(actions, done = false)
            if (english) ReviewFilterRow(state.filter, actions, english = true)
        }
    }
}

@Composable
private fun ReviewFilterRow(filter: ReviewFilter, actions: ScreenActions, english: Boolean) {
    val labels = listOfNotNull(filter.course?.title, filter.topic?.title,
        stringResource(filter.status.labelResource).takeUnless { filter.status == ReviewFilterStatus.DUE })
    val description = if (labels.isEmpty()) {
        stringResource(if (english) R.string.srs_filter_all_ielts else R.string.v2_review_01_025)
    } else {
        stringResource(R.string.srs_filter_active, labels.joinToString(" · "))
    }
    V2ActionRow(stringResource(R.string.v2_review_01_024), description,
        "67264.svg", { actions.navigate(ReviewRoutes.ReviewFilters) }, tone = StudyColor.Track, insetBorder = true)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DueCard(total: Int, sessionSize: Int, newCards: Int, english: Boolean) {
    val shape = RoundedCornerShape(16.dp)
    StudyPanel(
        modifier = Modifier.clip(shape).background(StudyColor.Outline.resolve()).padding(bottom = 2.dp),
        color = StudyColor.Surface, border = StudyColor.Outline, gap = if (english) 10 else 12,
        horizontalPadding = 18, verticalPadding = 18,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            V2IconBadge("24db7.svg")
            Column(Modifier.weight(1f)) {
                StudyText(stringResource(R.string.v2_review_01_004), size = if (english) 12 else 13,
                    lineHeight = if (english) 17 else 18, color = StudyColor.Muted, weight = FontWeight.Bold)
                StudyText(stringResource(if (english) R.string.srs_tab_academic_count else R.string.srs_tab_card_count, total),
                    size = if (english) 17 else 30, lineHeight = if (english) 23 else 38, weight = FontWeight.ExtraBold)
            }
        }
        if (sessionSize > 0) {
            val minutes = (sessionSize * 25 + 59) / 60
            val again = stringResource(R.string.srs_tab_again_count, sessionSize - newCards)
            val new = stringResource(R.string.srs_tab_new_count, newCards)
            if (english) {
                StudyText(stringResource(R.string.srs_tab_breakdown, again, new, minutes), size = 14, lineHeight = 20,
                    color = StudyColor.Text)
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (label in listOf(again, new, stringResource(R.string.srs_tab_estimate, minutes))) {
                        StudyText(label, Modifier.background(StudyColor.Track.resolve(), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp), size = 13, lineHeight = 18,
                            weight = FontWeight.Bold, color = StudyColor.Heading)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewWeek(days: List<ReviewDayCount>) {
    StudyText(stringResource(R.string.v2_review_01_009), size = 17, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val dayWidth = minOf(maxWidth / days.size, 40.dp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            days.forEachIndexed { index, day ->
                val active = index == 0
                val weekday = day.localDate.dayOfWeek.value
                val label = when {
                    active -> stringResource(R.string.v2_review_01_010)
                    weekday == 7 -> stringResource(R.string.v2_review_01_016)
                    else -> stringResource(R.string.srs_tab_weekday, weekday + 1)
                }
                Column(Modifier.width(dayWidth), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StudyText(label, size = 12, lineHeight = 16, weight = FontWeight.Bold,
                        color = if (active) StudyColor.Heading else StudyColor.Muted)
                    Box(Modifier.size(dayWidth, 40.dp)
                        .background((if (active) StudyColor.Primary else StudyColor.Track).resolve(), CircleShape),
                        contentAlignment = Alignment.Center) {
                        StudyText(day.count.toString(), size = 14, lineHeight = 20, weight = FontWeight.ExtraBold,
                            color = if (active) StudyColor.OnPrimary else StudyColor.Heading)
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.ReviewDone(nextDueAt: String?) {
    Box(Modifier.align(Alignment.CenterHorizontally).size(96.dp)
        .background(StudyColor.Highlight.resolve(), CircleShape), contentAlignment = Alignment.Center) {
        V2Asset("cdca7.svg", Modifier.size(48.dp))
    }
    StudyText(stringResource(R.string.v2_review_empty_001), Modifier.fillMaxWidth(), size = 26, lineHeight = 34,
        weight = FontWeight.ExtraBold, align = TextAlign.Center)
    StudyText(
        if (nextDueAt == null) stringResource(R.string.srs_tab_done_no_due)
        else stringResource(R.string.srs_tab_done_next_due, formatDue(nextDueAt)),
        Modifier.fillMaxWidth(), size = 15, lineHeight = 21, color = StudyColor.Muted, align = TextAlign.Center,
    )
}

@Composable
private fun ReviewGameRow(actions: ScreenActions, done: Boolean) {
    V2ActionRow(stringResource(if (done) R.string.v2_review_empty_006 else R.string.v2_review_01_028),
        stringResource(R.string.v2_review_empty_007), "af379.svg",
        { actions.navigate(PracticeRoutes.VocabularyGames) }, tone = StudyColor.BlueTint, insetBorder = true)
}
