package com.example.languagelearning.feature.practice.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.feature.practice.model.*

/** Figma 1.6: PRACTICE-08/20/21/22. Interactive local demo, no server grading. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WritingPracticeScreen(
    actions: ScreenActions = ScreenActions.Preview,
    language: WritingLanguage = WritingLanguage.EN,
    mode: WritingMode = WritingMode.ARRANGE,
    persistDemo: Boolean = true,
) {
    val context = LocalContext.current
    val store = remember(language, mode) { WritingDemoStore(context, language, mode) }
    var state by remember(language, mode) { mutableStateOf(if (persistDemo) store.load() else WritingSession()) }
    var showLeave by rememberSaveable { mutableStateOf(false) }
    var showResume by rememberSaveable(language, mode) {
        mutableStateOf(persistDemo && !state.finished && (state.selected.isNotEmpty() || state.firstResults.isNotEmpty()))
    }
    val samples = remember(language) { writingSamples(language) }
    val question = samples[state.questionIndex.coerceIn(samples.indices)]
    val arrange = mode == WritingMode.ARRANGE
    val words = if (arrange) question.tokens else question.options
    val pinyin = if (arrange) question.tokenPinyin else question.optionPinyin
    fun update(next: WritingSession) { state = next; if (persistDemo) store.save(next) }
    fun leave() { if (state.finished) actions.back() else showLeave = true }
    BackHandler { leave() }

    StudyScreen(footer = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
                showResume -> StudyButton(stringResource(R.string.writing_resume), { showResume = false })
                state.finished -> {
                    if (state.firstScore < samples.size) StudyButton(stringResource(R.string.writing_retry), { update(state.review()) })
                    StudyButton(stringResource(R.string.writing_restart), { update(WritingSession(pinyin = state.pinyin)) },
                        background = StudyColor.Surface, foreground = StudyColor.Heading)
                    StudyButton(stringResource(R.string.writing_back), { actions.back() },
                        background = StudyColor.Surface, foreground = StudyColor.Heading)
                }
                else -> StudyButton(stringResource(if (state.checked) R.string.writing_continue else R.string.writing_check),
                    onClick = { update(if (state.checked) state.next(samples.size)
                        else state.check(if (arrange) question.order else listOf(question.answer), mode, words.size)) },
                    modifier = Modifier.testTag("writing-check"),
                    enabled = state.checked || state.canCheck(mode, words.size))
            }
        }
    }) {
        TextButton(onClick = { leave() }, contentPadding = PaddingValues(0.dp)) {
            StudyText(stringResource(if (language == WritingLanguage.ZH) R.string.writing_context_zh else R.string.writing_context_en),
                size = 12, lineHeight = 17, weight = FontWeight.Bold, color = StudyColor.Heading)
        }
        StudyText(stringResource(when {
            showResume -> R.string.writing_resume_title
            state.finished -> R.string.writing_finished
            state.reviewing -> R.string.writing_retry
            arrange -> R.string.writing_arrange
            else -> R.string.writing_gap
        }), size = 28, lineHeight = 35, weight = FontWeight.Bold)
        StudyText(stringResource(R.string.writing_demo), size = 12, lineHeight = 17, color = StudyColor.Muted)
        if (showResume) {
            StudyPanel(color = StudyColor.Highlight) {
                StudyText(stringResource(R.string.writing_resume_detail, state.firstResults.size, samples.size))
                StudyText(stringResource(R.string.writing_resume_selection), color = StudyColor.Muted)
            }
        } else if (state.finished) {
            StudyProgress(1f)
            StudyPanel(color = StudyColor.Highlight) {
                StudyText(stringResource(R.string.writing_first_score, state.firstScore, samples.size),
                    size = 28, lineHeight = 36, weight = FontWeight.Bold, modifier = Modifier.testTag("writing-score"))
                StudyText(stringResource(if (state.reviewing) R.string.writing_review_done else R.string.writing_score_detail))
            }
            StudyText(stringResource(R.string.writing_no_band), color = StudyColor.Muted)
            state.firstResults.forEachIndexed { index, correct ->
                if (!correct) StudyPanel(color = StudyColor.Surface) {
                    StudyText(samples[index].sentence, size = 20, lineHeight = 28, weight = FontWeight.Bold)
                    if (language == WritingLanguage.ZH && state.pinyin) StudyText(samples[index].pinyin)
                    StudyText(stringResource(samples[index].explanation), color = StudyColor.Muted)
                }
            }
        } else {
            val count = if (state.reviewing) state.reviewQueue.size else samples.size
            StudyText(stringResource(if (state.reviewing) R.string.writing_review_step else R.string.writing_step, state.index + 1, count))
            StudyProgress((state.index + if (state.checked) 1f else 0f) / count)
            if (language == WritingLanguage.ZH) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StudyText(stringResource(R.string.writing_pinyin))
                Switch(checked = state.pinyin, onCheckedChange = { update(state.copy(pinyin = it)) },
                    modifier = Modifier.semantics { contentDescription = context.getString(R.string.writing_pinyin) })
            }
            StudyText(stringResource(question.prompt), size = 20, lineHeight = 28, weight = FontWeight.Bold)
            if (arrange) StudyPanel(border = StudyColor.Border, verticalPadding = 16) {
                if (state.selected.isEmpty()) StudyText(stringResource(R.string.writing_empty), color = StudyColor.Muted)
                else FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.selected.forEach { id ->
                        WordTile(words[id], pinyin.getOrNull(id).takeIf { state.pinyin }, "selected-$id", true,
                            enabled = !state.checked, onClick = { update(state.select(id, mode)) })
                    }
                }
            } else StudyText(question.gap, size = 24, lineHeight = 34, weight = FontWeight.Bold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                words.forEachIndexed { id, word ->
                    WordTile(word, pinyin.getOrNull(id).takeIf { state.pinyin }, "option-$id", id in state.selected,
                        enabled = !state.checked && (!arrange || id !in state.selected),
                        onClick = { update(state.select(id, mode)) })
                }
            }
            StudyText(stringResource(if (arrange) R.string.writing_remove_hint else R.string.writing_choose_hint),
                size = 14, lineHeight = 20, color = StudyColor.Muted)
            if (state.checked) StudyPanel(color = if (state.correct) StudyColor.Highlight else StudyColor.Surface,
                border = if (state.correct) StudyColor.Outline else StudyColor.Error,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.testTag("writing-feedback")) {
                StudyText(stringResource(if (state.correct) R.string.writing_correct else R.string.writing_wrong),
                    size = 20, lineHeight = 28, weight = FontWeight.Bold,
                    color = if (state.correct) StudyColor.Heading else StudyColor.Error)
                StudyText(question.sentence, size = 20, lineHeight = 28, weight = FontWeight.Bold)
                if (language == WritingLanguage.ZH && state.pinyin) StudyText(question.pinyin)
                StudyText(stringResource(question.explanation), color = StudyColor.Muted)
            }
        }
    }
    if (showLeave) AlertDialog(onDismissRequest = { showLeave = false },
        title = { Text(stringResource(R.string.writing_leave_title)) },
        text = { Text(stringResource(R.string.writing_leave_detail)) },
        confirmButton = { TextButton(onClick = { showLeave = false; actions.back() }) { Text(stringResource(R.string.writing_leave)) } },
        dismissButton = { TextButton(onClick = { showLeave = false }) { Text(stringResource(R.string.writing_stay)) } })
}

@Composable
private fun WordTile(word: String, pinyin: String?, tag: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(onClick, enabled = enabled, modifier = Modifier.heightIn(min = 52.dp).testTag(tag)
        .semantics { this.selected = selected }, shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, (if (selected) StudyColor.Primary else StudyColor.Outline).resolve()),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = (if (selected) StudyColor.Highlight else StudyColor.Surface).resolve(),
            contentColor = StudyColor.Heading.resolve(), disabledContentColor = StudyColor.Muted.resolve()),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
        Column { Text(word, style = MaterialTheme.typography.titleMedium); if (pinyin != null) Text(pinyin, style = StudyTypography.labelSmall) }
    }
}
