package com.example.languagelearning.feature.practice.screens

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.PracticePrompt
import com.example.languagelearning.domain.model.SelfPracticeSkill
import com.example.languagelearning.feature.practice.SelfPracticeUiState

/**
 * PRACTICE-23: course prompts for Writing and Speaking self-practice. Writing is done here; a speaking
 * prompt opens the recording flow (PRACTICE-09 → 17 → 19).
 */
@Composable
fun SelfPracticeScreen(state: SelfPracticeUiState, actions: ScreenActions,
    onSkill: (SelfPracticeSkill) -> Unit, onLoadMore: () -> Unit, onRetry: () -> Unit,
    onOpen: (PracticePrompt) -> Unit, onDraft: (String) -> Unit, onComplete: () -> Unit, onClose: () -> Unit) {
    val writing = state.current?.takeIf { state.skill == SelfPracticeSkill.WRITING }
    BackHandler(enabled = writing != null && !state.saving, onBack = onClose)
    StudyScreen(footer = writing?.let { {
        if (state.saved) StudyButton(stringResource(R.string.self_practice_other), onClose)
        else StudyButton(stringResource(R.string.self_practice_done), onComplete, enabled = !state.saving)
    } }) {
        V2TopBar(stringResource(R.string.self_practice_context), stringResource(R.string.self_practice_title),
            if (writing != null && !state.saving) onClose else actions.back)
        if (writing != null) WritingPrompt(writing, state, onDraft) else PromptPicker(state, onSkill, onLoadMore, onRetry, onOpen)
    }
}

@Composable
private fun PromptPicker(state: SelfPracticeUiState, onSkill: (SelfPracticeSkill) -> Unit, onLoadMore: () -> Unit,
    onRetry: () -> Unit, onOpen: (PracticePrompt) -> Unit) {
    StudyText(stringResource(R.string.self_practice_intro), size = 13, lineHeight = 18, color = StudyColor.Muted)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(SelfPracticeSkill.WRITING to R.string.self_practice_writing, SelfPracticeSkill.SPEAKING to R.string.self_practice_speaking)
            .forEach { (skill, label) ->
                FilterChip(selected = state.skill == skill, onClick = { onSkill(skill) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = StudyColor.Highlight.resolve(),
                        selectedLabelColor = StudyColor.Heading.resolve(), containerColor = StudyColor.Surface.resolve()),
                    label = { StudyText(stringResource(label), size = 14) })
            }
    }
    val list = state.list
    when {
        state.courseId == null -> StudyText(stringResource(R.string.self_practice_no_course), color = StudyColor.Muted)
        list.error != null && list.prompts.isEmpty() -> {
            OperationStatus(list.error, null)
            StudyButton(stringResource(R.string.self_practice_retry), onRetry, enabled = !list.loading)
        }
        list.loaded && list.prompts.isEmpty() -> StudyText(stringResource(R.string.self_practice_empty), color = StudyColor.Muted)
    }
    list.prompts.forEach { prompt ->
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, onClick = { onOpen(prompt) }) {
            StudyText(prompt.prompt, weight = FontWeight.Bold)
            prompt.guidance?.let { StudyText(it, size = 13, lineHeight = 18, color = StudyColor.Muted) }
        }
    }
    if (list.loading) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CircularProgressIndicator(Modifier.size(20.dp)); StudyText(stringResource(R.string.self_practice_loading), color = StudyColor.Muted)
    }
    if (list.error != null && list.prompts.isNotEmpty()) OperationStatus(list.error, null)
    if (list.canLoadMore) StudyButton(stringResource(R.string.self_practice_more), onLoadMore,
        background = StudyColor.Surface, foreground = StudyColor.Text)
}

@Composable
private fun WritingPrompt(prompt: PracticePrompt, state: SelfPracticeUiState, onDraft: (String) -> Unit) {
    StudyText(prompt.prompt, size = 20, lineHeight = 28, weight = FontWeight.ExtraBold)
    prompt.guidance?.let { StudyText(it, size = 14, lineHeight = 20, color = StudyColor.Muted) }
    OperationStatus(state.error, if (state.saved) stringResource(R.string.self_practice_saved) else null)
    if (!state.saved) StudyField(stringResource(R.string.self_practice_answer), "", stringResource(R.string.self_practice_answer_note),
        state.draft, onDraft, multiline = true, enabled = !state.saving)
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SelfPracticeScreenPreview() {
    StudyChineseTheme { SelfPracticeScreen(SelfPracticeUiState(courseId = "c"), ScreenActions.Preview, {}, {}, {}, {}, {}, {}, {}) }
}
