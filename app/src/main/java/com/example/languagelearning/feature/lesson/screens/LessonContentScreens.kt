package com.example.languagelearning.feature.lesson.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.feature.course.CourseCompletion
import com.example.languagelearning.feature.lesson.LessonUiState

@Composable
fun LessonListScreen(course: Course?, units: List<CourseUnit>, state: LessonUiState,
    actions: ScreenActions, courseLoading: Boolean, courseError: String?,
    onUnit: (String?) -> Unit, onLesson: (Lesson) -> Unit, onRetry: () -> Unit,
    progress: CourseProgress? = null, progressError: String? = null) {
    StudyScreen {
        V2TopBar(course?.title ?: stringResource(R.string.tab_course), stringResource(R.string.remote_lessons), actions.back)
        // The course title falls back to the tab name while it loads; the lesson placeholders below show progress.
        RequestStatus(false, courseError ?: progressError, stringResource(R.string.remote_retry), onRetry)
        progress?.let { CourseCompletion(it) }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = state.unitId == null, onClick = { onUnit(null) }, label = { StudyText(stringResource(R.string.remote_all), size = 14) })
            units.forEach { unit ->
                FilterChip(selected = state.unitId == unit.id, onClick = { onUnit(unit.id) }, label = { StudyText(unit.title, size = 14) })
            }
        }
        // Lessons already on screen stay put while they refresh; placeholders only when there are none yet.
        if ((state.loading || courseLoading) && state.lessons.isEmpty()) repeat(4) { StudySkeleton(lines = 1, description = stringResource(R.string.remote_loading_lessons)) }
        RequestStatus(false, state.error, stringResource(R.string.remote_retry), onRetry)
        if (state.loaded && !state.loading && state.error == null && state.lessons.isEmpty())
            StudyText(stringResource(R.string.remote_no_lessons), color = StudyColor.Muted)
        state.lessons.forEach { lesson ->
            val unitTitle = units.firstOrNull { it.id == lesson.unitId }?.title.orEmpty()
            V2ActionRow(lesson.title, unitTitle, "87bd7.svg", { onLesson(lesson) })
        }
    }
}

@Composable
fun LessonContentScreen(state: LessonUiState, actions: ScreenActions, onRetry: () -> Unit,
    onPlayAudio: (String) -> Unit, onBackToLessons: () -> Unit, mediaError: String? = null,
    onStartExercises: () -> Unit = {}, onRetryProgress: () -> Unit = onRetry) {
    StudyScreen {
        V2TopBar(stringResource(R.string.remote_lessons), stringResource(R.string.remote_lesson_content), actions.back)
        OperationStatus(mediaError, null)
        if (state.detailLoading && state.lesson == null) StudySkeleton(lines = 4, description = stringResource(R.string.remote_lesson_content))
        RequestStatus(false, state.detailError, stringResource(R.string.remote_retry), onRetry)
        state.lesson?.let { lesson ->
            StudyText(lesson.title, size = 28, lineHeight = 36, weight = FontWeight.ExtraBold)
            if (state.progressLoading && state.progress == null)
                StudyText(stringResource(R.string.remote_loading_progress), color = StudyColor.Muted)
            state.progress?.let { progress ->
                StudyPanel(color = StudyColor.Surface) {
                    StudyText(stringResource(when (progress.status) {
                        "completed" -> R.string.remote_completed
                        "in_progress" -> R.string.remote_in_progress
                        else -> R.string.remote_not_started
                    }), weight = FontWeight.Bold)
                    StudyText(stringResource(R.string.remote_attempts, progress.attemptCount), color = StudyColor.Muted)
                    progress.bestScore?.let { StudyText(stringResource(R.string.remote_best_score, it), color = StudyColor.Muted) }
                }
            }
            OperationStatus(state.progressError, null)
            if (state.progressError != null) StudyButton(stringResource(R.string.remote_retry_progress), onRetryProgress)
            val stimuli = lesson.content?.stimuli.orEmpty()
            if (stimuli.isEmpty()) StudyText(stringResource(R.string.remote_no_content), color = StudyColor.Muted)
            stimuli.forEach { stimulus ->
                if (stimulus.type == "text" && !stimulus.text.isNullOrBlank()) {
                    StudyPanel(color = StudyColor.Surface) { StudyText(stimulus.text) }
                } else if (stimulus.type == "audio" && !stimulus.mediaUrl.isNullOrBlank()) {
                    StudyButton(stringResource(R.string.remote_play_audio), { onPlayAudio(stimulus.mediaUrl) },
                        background = StudyColor.Surface, foreground = StudyColor.Heading)
                } else if (stimulus.type == "image" && !stimulus.mediaUrl.isNullOrBlank()) {
                    LessonImage(stimulus.mediaUrl, stimulus.text)
                }
            }
            LessonVocabulary(state)
            StudyButton(stringResource(R.string.exercise_start), onStartExercises, enabled = !state.detailLoading && state.detailError == null)
        }
        StudyButton(stringResource(R.string.remote_back_lessons), onBackToLessons,
            background = StudyColor.Surface, foreground = StudyColor.Heading)
    }
}

@Composable
private fun LessonVocabulary(state: LessonUiState) {
    val lexemes = state.lexemes
    if (lexemes == null && !state.lexemesLoading && state.lexemesError == null) return
    StudyText(stringResource(R.string.lesson_vocab_title), size = 20, weight = FontWeight.ExtraBold)
    if (state.lexemesLoading && lexemes == null) StudyText(stringResource(R.string.lesson_vocab_loading), color = StudyColor.Muted)
    OperationStatus(state.lexemesError, null)
    if (lexemes != null && lexemes.isEmpty()) StudyText(stringResource(R.string.lesson_vocab_empty), color = StudyColor.Muted)
    lexemes.orEmpty().forEach { lexeme ->
        StudyPanel(color = StudyColor.Surface, gap = 2) {
            StudyText(listOfNotNull(lexeme.text, lexeme.pronunciation).joinToString("  ·  "), weight = FontWeight.Bold, color = StudyColor.Heading)
            lexeme.meanings.firstOrNull()?.let { StudyText(listOfNotNull(it.partOfSpeech, it.gloss).joinToString(" · "), size = 14, color = StudyColor.Muted) }
        }
    }
}
