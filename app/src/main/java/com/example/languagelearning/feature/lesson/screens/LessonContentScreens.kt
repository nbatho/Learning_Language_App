package com.example.languagelearning.feature.lesson.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.feature.course.screens.CourseInfoCard
import com.example.languagelearning.feature.lesson.LessonUiState
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes

@Composable
fun LessonListScreen(course: Course?, units: List<CourseUnit>, state: LessonUiState,
    actions: ScreenActions, courseLoading: Boolean, courseError: String?,
    onUnit: (String?) -> Unit, onLesson: (Lesson) -> Unit, onRetry: () -> Unit,
    progress: CourseProgress? = null, progressError: String? = null, ielts: Boolean = false,
    lessonProgress: Map<String, LessonProgress> = emptyMap()) {
    val next = state.lessons.firstOrNull { lessonProgress[it.id]?.status != "completed" }
        ?.takeIf { lessonProgress[it.id] != null }
    StudyScreen(gap = 12, topPadding = 12, footer = if (ielts && next != null) ({
        StudyButton(stringResource(R.string.home_01_008), { onLesson(next) })
    }) else null) {
        val title = stringResource(if (ielts) R.string.learning_ielts_roadmap else R.string.learning_hsk_roadmap)
        val courseTitle = course?.title ?: stringResource(R.string.tab_course)
        if (ielts) {
            V2TopBar(courseTitle, title, actions.back, trailing = progress?.let { data ->
                { RoadmapCount(data.completedLessons, data.totalLessons) }
            })
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    StudyText(courseTitle, size = 13, lineHeight = 18, weight = FontWeight.Bold, color = StudyColor.Muted)
                    StudyText(title, size = 28, lineHeight = 36)
                }
                V2BackButton(actions.back)
            }
        }
        progress?.let {
            StudyProgress((it.percent / 100.0).toFloat().coerceIn(0f, 1f))
            if (!ielts) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                V2Asset("525c7.svg", Modifier.size(16.dp))
                StudyText(stringResource(R.string.learning_roadmap_completed, it.completedLessons, it.totalLessons),
                    size = 12, lineHeight = 17, color = StudyColor.Muted)
            }
        }
        if (state.unitId != null) V2ActionRow(stringResource(R.string.learning_all_units), "", "24db7.svg", { onUnit(null) })
        RequestStatus(false, courseError ?: progressError, stringResource(R.string.remote_retry), onRetry)
        RequestStatus(false, state.error, stringResource(R.string.remote_retry), onRetry)
        if ((state.loading || courseLoading) && state.lessons.isEmpty())
            repeat(4) { StudySkeleton(lines = 1, description = stringResource(R.string.remote_loading_lessons)) }
        if (state.loaded && !state.loading && state.error == null && state.lessons.isEmpty())
            StudyText(stringResource(R.string.remote_no_lessons), color = StudyColor.Muted)
        var number = 0
        state.lessons.groupBy { it.unitId }.entries.forEachIndexed { index, (unitId, items) ->
            val unit = units.firstOrNull { it.id == unitId }
            if (ielts && index > 0 && state.unitId == null && unit != null) {
                CourseInfoCard(unit.title, stringResource(R.string.remote_unit_order, unit.order),
                    items.joinToString(" · ") { it.title }, "38df2.svg", StudyColor.Track, accent = false,
                    onClick = { onUnit(unitId) })
                number += items.size
            } else {
                unit?.let {
                    StudyText(it.title, size = 17, lineHeight = 23, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                }
                items.forEach { item ->
                    number++
                    RoadmapLesson(item, number, lessonProgress[item.id], item.id == next?.id, ielts) { onLesson(item) }
                }
            }
        }
    }
}

@Composable
private fun RoadmapCount(completed: Int, total: Int) {
    Row(Modifier.background(StudyColor.Track.resolve(), CircleShape).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        V2Asset("29545.svg", Modifier.size(18.dp))
        StudyText("$completed / $total", size = 14, lineHeight = 20, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
    }
}

@Composable
private fun RoadmapLesson(lesson: Lesson, number: Int, progress: LessonProgress?, next: Boolean, ielts: Boolean,
    onClick: () -> Unit) {
    val done = progress?.status == "completed"
    val active = next || progress?.status == "in_progress"
    val fill = when {
        done -> StudyColor.Highlight
        active -> StudyColor.BlueTint
        else -> StudyColor.Surface
    }
    val edge = when {
        done -> StudyColor.PrimaryEdge
        active -> StudyColor.Blue
        else -> StudyColor.Border
    }
    val badge = when {
        done -> StudyColor.Primary
        active -> StudyColor.Blue
        else -> StudyColor.Track
    }
    StudyPanel(color = fill, border = edge, verticalPadding = 12, horizontalPadding = 16, onClick = onClick) {
        Row(Modifier.fillMaxWidth().heightIn(min = 42.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(32.dp).background(badge.resolve(), CircleShape), contentAlignment = Alignment.Center) {
                StudyText(if (ielts) number.toString() else number.toString().padStart(2, '0'), size = 14,
                    lineHeight = 20, weight = FontWeight.ExtraBold,
                    color = if (active && !done) StudyColor.OnPrimary else StudyColor.Heading)
            }
            Column(Modifier.weight(1f)) {
                StudyText(lesson.title, size = 16, lineHeight = 22, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            val status = when {
                progress?.status == "not_started" && next -> R.string.learning_next_lesson
                progress != null -> lessonStatus(progress)
                else -> null
            }
            if (status != null) StudyText(stringResource(status), size = 13,
                    lineHeight = 18, color = StudyColor.Muted)
            }
            if (done) V2Asset("e9cf1.svg", Modifier.size(22.dp))
        }
    }
}

@Composable
fun LessonContentScreen(state: LessonUiState, actions: ScreenActions, onRetry: () -> Unit,
    onPlayAudio: (String) -> Unit, mediaError: String? = null,
    onStartExercises: () -> Unit = {}, onRetryProgress: () -> Unit = onRetry,
    ielts: Boolean = false, course: Course? = null, unit: CourseUnit? = null) {
    val lesson = state.lesson
    val stimuli = lesson?.content?.stimuli.orEmpty()
    val objective = lesson?.content?.objective
    val blocks = lesson?.content?.blocks.orEmpty()
    val hasAudio = stimuli.any { it.type == "audio" && !it.mediaUrl.isNullOrBlank() }
    val header = if (ielts) course?.title else listOfNotNull(course?.title, unit?.title)
        .joinToString(" · ").takeIf { it.isNotEmpty() }
    val actionLabel = when {
        !ielts -> R.string.v2_lesson_02_020
        hasAudio -> R.string.v2_lesson_07_013
        else -> R.string.exercise_start
    }
    StudyScreen(gap = 16, topPadding = 12, footerVerticalPadding = 16, footer = lesson?.let {
        { StudyButton(stringResource(actionLabel), onStartExercises, enabled = !state.detailLoading && state.detailError == null) }
    }) {
        V2TopBar(header ?: stringResource(R.string.remote_lessons),
            lesson?.title ?: stringResource(R.string.remote_lesson_content), actions.back)
        OperationStatus(mediaError, null)
        if (state.detailLoading && lesson == null) StudySkeleton(lines = 4, description = stringResource(R.string.remote_lesson_content))
        RequestStatus(false, state.detailError, stringResource(R.string.remote_retry), onRetry)
        if (lesson != null) {
            if (ielts && unit != null) StudyText(unit.title, size = 15, lineHeight = 22, color = StudyColor.Muted)
            if (!objective.isNullOrBlank())
                LessonInfoCard(stringResource(R.string.lesson_content_objective), objective, "0cb74.svg", StudyColor.Track)
            blocks.forEach { block ->
                StudyPanel {
                    val label = when (block.type) {
                        "context" -> R.string.lesson_content_context
                        "example" -> R.string.lesson_content_example
                        "strategy" -> R.string.lesson_content_strategy
                        else -> R.string.remote_lesson_content
                    }
                    StudyText(stringResource(label), weight = FontWeight.Bold, color = StudyColor.Heading)
                    StudyText(block.text, size = 15, lineHeight = 22)
                }
            }
            if (!ielts) LessonVocabulary(state, ielts, onPlayAudio)
            val orderedStimuli = if (ielts) stimuli.sortedBy { it.type != "audio" } else stimuli
            orderedStimuli.forEach { stimulus ->
                when {
                    stimulus.type == "text" && !stimulus.text.isNullOrBlank() -> {
                        LessonInfoCard(stringResource(if (ielts) R.string.v2_lesson_07_007 else R.string.v2_lesson_07_010),
                            stimulus.text, if (ielts) "ca6d1.svg" else "0cb74.svg",
                            if (ielts) StudyColor.BlueTint else StudyColor.Track,
                            if (ielts) StudyColor.Outline else StudyColor.Border)
                    }
                    stimulus.type == "audio" && !stimulus.mediaUrl.isNullOrBlank() ->
                        LessonAudioCard(stimulus, ielts) { onPlayAudio(stimulus.mediaUrl) }
                    stimulus.type == "image" && !stimulus.mediaUrl.isNullOrBlank() -> LessonImage(stimulus.mediaUrl, stimulus.text)
                }
            }
            if (ielts) LessonVocabulary(state, ielts, onPlayAudio)
            if (stimuli.isEmpty() && objective.isNullOrBlank() && blocks.isEmpty() &&
                state.lexemes.isNullOrEmpty() && !state.lexemesLoading)
                StudyText(stringResource(R.string.remote_no_content), color = StudyColor.Muted)
            state.progress?.let { progress ->
                val detail = listOfNotNull(
                    stringResource(R.string.remote_attempts, progress.attemptCount),
                    progress.bestScore?.let { stringResource(R.string.remote_best_score, it) }
                ).joinToString(" · ")
                LessonInfoCard(stringResource(R.string.learning_lesson_progress), stringResource(lessonStatus(progress)),
                    if (ielts) "0cb74.svg" else "b4402.svg",
                    if (ielts) StudyColor.Track else StudyColor.Highlight, description = detail)
            }
            if (state.progressLoading && state.progress == null)
                StudyText(stringResource(R.string.remote_loading_progress), color = StudyColor.Muted)
            RequestStatus(false, state.progressError, stringResource(R.string.remote_retry_progress), onRetryProgress)
        }
    }
}

@Composable
private fun LessonInfoCard(label: String, title: String, icon: String, tone: StudyColor,
    border: StudyColor = StudyColor.Border, description: String? = null) {
    StudyPanel(color = StudyColor.Surface, border = border, gap = 10) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            V2IconBadge(icon, tone)
            Column(Modifier.weight(1f)) {
                StudyText(label, size = 12, lineHeight = 17, weight = FontWeight.Bold, color = StudyColor.Muted)
                StudyText(title, size = 17, lineHeight = 23, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            }
        }
        description?.let { StudyText(it, size = 14, lineHeight = 20) }
    }
}

@Composable
private fun LessonAudioCard(stimulus: LessonStimulus, ielts: Boolean, onPlay: () -> Unit) {
    val label = stringResource(R.string.remote_play_audio)
    StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, horizontalPadding = 16,
        verticalPadding = 14, onClick = onPlay) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(48.dp).background(StudyColor.Primary.resolve(), CircleShape), contentAlignment = Alignment.Center) {
                V2Asset("f64b3.svg", Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StudyText(stimulus.text?.takeIf { it.isNotBlank() } ?: label, size = 15, lineHeight = 20,
                    weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                V2Part(if (ielts) LessonRoutes.EnglishLesson else LessonRoutes.LessonOverview, "Wave")
                if (!stimulus.text.isNullOrBlank())
                    StudyText(label, size = 12, lineHeight = 16, weight = FontWeight.Bold, color = StudyColor.Muted)
            }
        }
    }
}

@Composable
private fun LessonVocabulary(state: LessonUiState, ielts: Boolean, onPlayAudio: (String) -> Unit) {
    val lexemes = state.lexemes
    if (lexemes == null && !state.lexemesLoading && state.lexemesError == null) return
    StudyText(if (lexemes == null || ielts) stringResource(R.string.lesson_vocab_title)
        else stringResource(R.string.learning_vocab_count, lexemes.size),
        size = 17, lineHeight = 23, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
    if (state.lexemesLoading && lexemes == null) StudyText(stringResource(R.string.lesson_vocab_loading), color = StudyColor.Muted)
    OperationStatus(state.lexemesError, null)
    if (lexemes != null && lexemes.isEmpty()) StudyText(stringResource(R.string.lesson_vocab_empty), color = StudyColor.Muted)
    lexemes.orEmpty().forEach { word ->
        StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, horizontalPadding = 16, verticalPadding = 10) {
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!ielts) StudyText(word.text, modifier = Modifier.widthIn(max = 110.dp), size = 24, lineHeight = 32,
                    weight = FontWeight.Bold, color = StudyColor.Heading)
                Column(Modifier.weight(1f)) {
                    if (ielts) StudyText(word.text, size = 16, lineHeight = 22, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                    word.pronunciation?.let {
                        StudyText(it, size = 15, lineHeight = 20, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                    }
                    word.meanings.firstOrNull()?.let { meaning ->
                        StudyText(listOfNotNull(meaning.partOfSpeech, meaning.gloss).joinToString(" · "),
                            size = 13, lineHeight = 18, color = StudyColor.Muted)
                    }
                }
                word.audioUrl?.takeIf { it.isNotBlank() }?.let { url ->
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button,
                        onClickLabel = stringResource(R.string.remote_play_audio)) { onPlayAudio(url) },
                        contentAlignment = Alignment.Center) { V2IconBadge("7b05c.svg") }
                }
            }
        }
    }
}

private fun lessonStatus(progress: LessonProgress): Int = when (progress.status) {
    "completed" -> R.string.remote_completed
    "in_progress" -> R.string.remote_in_progress
    else -> R.string.remote_not_started
}
