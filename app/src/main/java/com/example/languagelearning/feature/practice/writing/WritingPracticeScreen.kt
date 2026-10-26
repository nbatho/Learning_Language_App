package com.example.languagelearning.feature.practice.writing

import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.feature.practice.writing.*

/** Figma V2: PRACTICE-08/20/21/22. Interactive local demo, no server grading. */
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
    fun update(next: WritingSession) { state = next; if (persistDemo) store.save(next) }
    fun leave() { if (state.finished) actions.back() else showLeave = true }
    BackHandler { leave() }

    WritingPresentation(language, mode, state, showResume, actions, ::update, { showResume = false }, ::leave)
    if (showLeave) AlertDialog(onDismissRequest = { showLeave = false },
        title = { Text(stringResource(R.string.writing_leave_title)) },
        text = { Text(stringResource(R.string.writing_leave_detail)) },
        confirmButton = { TextButton(onClick = { showLeave = false; actions.back() }) { Text(stringResource(R.string.writing_leave)) } },
        dismissButton = { TextButton(onClick = { showLeave = false }) { Text(stringResource(R.string.writing_stay)) } })
}
