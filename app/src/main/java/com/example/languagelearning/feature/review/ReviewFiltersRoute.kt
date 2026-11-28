package com.example.languagelearning.feature.review

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.V2IconBadge
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.ReviewFilter
import com.example.languagelearning.domain.model.ReviewFilterOptions
import com.example.languagelearning.domain.model.ReviewFilterStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

@Composable
internal fun ReviewFiltersRoute(viewModel: ReviewViewModel, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ReviewFilterForm(
        state.filter, state.languageCode, state.courseId, actions.back,
        loadOptions = { viewModel.filterOptions(state.languageCode) },
        loadCount = { viewModel.previewFilter(state.languageCode, state.courseId, it) },
        onApply = { viewModel.applyFilter(it); actions.back() },
    )
}

@Composable
internal fun ReviewFilterForm(
    initial: ReviewFilter,
    languageCode: String,
    courseId: String?,
    onBack: () -> Unit,
    loadOptions: suspend () -> ReviewFilterOptions,
    loadCount: suspend (ReviewFilter) -> Int,
    onApply: (ReviewFilter) -> Unit,
) {
    var draft by remember(initial, languageCode, courseId) { mutableStateOf(initial) }
    var optionsRetry by remember { mutableIntStateOf(0) }
    var countRetry by remember { mutableIntStateOf(0) }
    var optionsResult by remember(languageCode, optionsRetry) { mutableStateOf<Result<ReviewFilterOptions>?>(null) }
    val options = optionsResult?.getOrNull()
    val selection = draft
    var countResult by remember(languageCode, courseId, options, selection, countRetry) { mutableStateOf<Result<Int>?>(null) }
    LaunchedEffect(languageCode, optionsRetry) {
        optionsResult = loadReviewFilterData { loadOptions() }
    }
    LaunchedEffect(languageCode, courseId, options, selection, countRetry) {
        if (options != null) {
            delay(180)
            countResult = loadReviewFilterData { loadCount(selection) }
        }
    }
    val count = countResult?.getOrNull()
    StudyScreen(topPadding = 12, footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(
                if (count == null) stringResource(R.string.srs_filter_apply)
                else stringResource(R.string.srs_filter_apply_count, count),
                { onApply(selection) }, enabled = count != null,
            )
            StudyButton(stringResource(R.string.v2_review_05_021), { draft = ReviewFilter() },
                background = StudyColor.Surface, border = StudyColor.Outline)
        }
    }) {
        V2TopBar(stringResource(R.string.v2_review_05_001), stringResource(R.string.v2_review_05_002), onBack)
        StudyText(stringResource(R.string.srs_filter_intro), size = 15, lineHeight = 22, color = StudyColor.Muted)
        RequestStatus(optionsResult == null, optionsResult?.exceptionOrNull()?.let(::errorMessage),
            stringResource(R.string.remote_retry), { optionsRetry++ })

        if (options != null) {
            FilterLabel(R.string.v2_review_05_004)
            FilterChips {
                FilterChip(stringResource(R.string.v2_review_05_008), draft.course == null) { draft = draft.copy(course = null) }
                options.courses.forEach { course ->
                    FilterChip(course.title, draft.course?.id == course.id) { draft = draft.copy(course = course) }
                }
            }
            FilterLabel(R.string.v2_review_05_007)
            FilterChips {
                FilterChip(stringResource(R.string.v2_review_05_008), draft.topic == null) { draft = draft.copy(topic = null) }
                options.topics.forEach { topic ->
                    FilterChip(topic.title, draft.topic?.id == topic.id) { draft = draft.copy(topic = topic) }
                }
            }
            FilterLabel(R.string.v2_review_05_013)
            FilterChips {
                ReviewFilterStatus.entries.forEach { status ->
                    FilterChip(stringResource(status.labelResource), draft.status == status) { draft = draft.copy(status = status) }
                }
            }
            if (count != null) {
                StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, gap = 10,
                    horizontalPadding = 18, verticalPadding = 18) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        V2IconBadge("24db7.svg")
                        Column(Modifier.weight(1f)) {
                            StudyText(stringResource(R.string.v2_review_05_017), size = 12, lineHeight = 17,
                                weight = FontWeight.Bold, color = StudyColor.Muted)
                            StudyText(stringResource(R.string.srs_filter_matches, count), size = 17, lineHeight = 23,
                                weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                        }
                    }
                    StudyText(listOfNotNull(draft.course?.title, draft.topic?.title, stringResource(draft.status.labelResource))
                        .joinToString(" · "), size = 14, lineHeight = 20)
                }
            } else {
                RequestStatus(countResult == null, countResult?.exceptionOrNull()?.let(::errorMessage),
                    stringResource(R.string.remote_retry), { countRetry++ })
            }
        }
    }
}

internal val ReviewFilterStatus.labelResource: Int
    get() = when (this) {
        ReviewFilterStatus.DUE -> R.string.v2_review_05_014
        ReviewFilterStatus.NEW -> R.string.v2_review_05_015
        ReviewFilterStatus.ALL -> R.string.v2_review_05_016
    }

@Composable
private fun FilterLabel(label: Int) {
    StudyText(stringResource(label), size = 17, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterChips(content: @Composable FlowRowScope.() -> Unit) {
    FlowRow(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(Modifier.clip(CircleShape).background((if (selected) StudyColor.Highlight else StudyColor.Surface).resolve())
        .border(2.dp, (if (selected) StudyColor.PrimaryEdge else StudyColor.Border).resolve(), CircleShape)
        .selectable(selected, role = Role.RadioButton, onClick = onClick)
        .heightIn(min = 40.dp).padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
        StudyText(label, size = 14, lineHeight = 20, color = StudyColor.Heading,
            weight = if (selected) FontWeight.ExtraBold else FontWeight.Bold)
    }
}

private suspend fun <T> loadReviewFilterData(load: suspend () -> T): Result<T> =
    try {
        Result.success(load())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Result.failure(error)
    }
