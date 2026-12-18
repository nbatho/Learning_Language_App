package com.example.languagelearning.feature.course.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.languagelearning.feature.chat.navigation.ChatRoutes
import com.example.languagelearning.feature.course.CourseCompletion
import com.example.languagelearning.feature.course.CourseUiState
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.lesson.navigation.lessonOverviewRoute
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

@Composable
fun CourseCatalogScreen(state: CourseUiState, actions: ScreenActions, enrolledOnly: Boolean,
    onCourse: (Course) -> Unit, onRetry: () -> Unit, showBack: Boolean = !enrolledOnly,
    activeCourse: Course? = null, progress: CourseProgress? = null, nextLesson: Lesson? = null) {
    if (enrolledOnly) {
        CourseHub(state, actions, activeCourse, progress, nextLesson, onCourse, onRetry, showBack)
        return
    }
    val programs = state.courses.sortedBy { it.languageCode != "zh" }
    val hsk = programs.firstOrNull { it.languageCode == "zh" }
    val ielts = programs.firstOrNull { it.languageCode == "en" }
    val frame = CourseRoutes.ChooseCourse
    StudyScreen(footer = if (hsk == null && ielts == null) null else ({
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            hsk?.let { StudyButton(stringResource(R.string.v2_course_01_011), { onCourse(it) }) }
            ielts?.let {
                StudyButton(stringResource(R.string.v2_course_01_012), { onCourse(it) },
                    background = StudyColor.Surface, border = StudyColor.Outline)
            }
        }
    })) {
        if (showBack) V2BackButton(actions.back)
        V2Part(frame, "Header", Modifier.fillMaxWidth())
        CatalogStatus(state, onRetry, empty = programs.isEmpty())
        programs.forEach { course ->
            val english = course.languageCode == "en"
            CourseInfoCard(course.title, languageName(course.languageCode), course.level,
                if (english) "b2f03.svg" else "87bd7.svg",
                if (english) StudyColor.BlueTint else StudyColor.Highlight,
                accent = true, onClick = { onCourse(course) })
        }
        if (programs.isNotEmpty()) V2Part(frame, "Note", Modifier.fillMaxWidth())
    }
}

@Composable
private fun CourseHub(state: CourseUiState, actions: ScreenActions, active: Course?, progress: CourseProgress?,
    next: Lesson?, onCourse: (Course) -> Unit, onRetry: () -> Unit, showBack: Boolean) {
    val ielts = state.learningLanguage == "en"
    val frame = if (ielts) CourseRoutes.MyCoursesIelts else CourseRoutes.MyCourses
    val programs = state.visibleCourses(enrolledOnly = true)
    StudyScreen(gap = 14) {
        if (showBack) V2BackButton(actions.back)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val label = active?.level?.takeIf { it.isNotBlank() && it != "Chưa xác định" } ?: languageName(state.learningLanguage)
            if (ielts) StudyText(active?.title ?: label, size = 13, lineHeight = 18, weight = FontWeight.Bold, color = StudyColor.Muted)
            else StudyText(label, size = 13, lineHeight = 18, weight = FontWeight.Bold, color = StudyColor.Muted)
            StudyText(stringResource(R.string.tab_course), size = 28, lineHeight = 36)
        }
        CatalogStatus(state, onRetry, empty = programs.isEmpty(), enrolledOnly = true)
        active?.let { course ->
            val count = progress?.let { stringResource(R.string.learning_roadmap_completed, it.completedLessons, it.totalLessons) }
            val ratio = progress?.let { (it.percent / 100.0).toFloat().coerceIn(0f, 1f) }
            CourseInfoCard(course.title, count.orEmpty(), if (ielts) next?.title.orEmpty() else "",
                "87bd7.svg", StudyColor.Highlight, accent = true, onClick = { onCourse(course) }) {
                if (!ielts) ratio?.let { StudyProgress(it) }
            }
            if (ielts) ratio?.let { StudyProgress(it) }
            if (next != null) {
                V2ActionRow(
                    title = stringResource(R.string.home_01_008),
                    description = next.title,
                    asset = "87bd7.svg",
                    onClick = { actions.navigate(lessonOverviewRoute(next, ielts)) },
                    insetBorder = true,
                )
            }
        }
        if (active == null && state.loaded) {
            StudyButton(stringResource(R.string.remote_find_courses), { actions.navigate(CourseRoutes.ChooseCourse) })
        }
        V2Part(frame, "Section label")
        if (ielts) {
            val labels = V2Bindings(texts = mapOf(
                stringResource(R.string.v2_course_06_008) to stringResource(R.string.course_writing_skill),
                stringResource(R.string.v2_course_06_010) to stringResource(R.string.course_writing_skill)
            ))
            V2Part(frame, "287:4623", Modifier.fillMaxWidth(), bindings = labels, actions = actions)
            V2Part(frame, "287:4650", Modifier.fillMaxWidth(), actions = actions)
        } else {
            V2Part(frame, "Practice grid", Modifier.fillMaxWidth(), actions = actions)
            val speaking = LearningFeature.SPEAKING.code
            val language = state.languages.firstOrNull { it.code == state.learningLanguage }
            if (active != null && active.featureFlags[speaking] != false && language?.capabilities?.get(speaking) != false) {
                V2ActionRow(
                    title = stringResource(R.string.self_practice_title),
                    description = stringResource(R.string.self_practice_speaking),
                    asset = "7cf67.svg",
                    onClick = { actions.navigate(PracticeRoutes.SelfPractice) },
                    insetBorder = true,
                )
            }
            V2Part(frame, "Row / Trò chơi từ vựng", Modifier.fillMaxWidth(), actions = actions)
        }
        V2Part(frame, "Row / Kiểm tra & kết quả", Modifier.fillMaxWidth(), actions = actions,
            bindings = V2Bindings(texts = mapOf(
                stringResource(if (ielts) R.string.v2_course_06_016 else R.string.v2_course_04_019)
                    to stringResource(R.string.course_assessment_description),
            )))
        V2ActionRow(
            title = stringResource(R.string.v2_chat_01_002),
            description = stringResource(R.string.v2_chat_01_004),
            asset = "50b38.svg",
            onClick = { actions.navigate(ChatRoutes.ChatHome) },
            insetBorder = true,
        )
    }
}

private data class StudyChoice(val languageCode: String, val course: Course?) {
    val key get() = course?.id ?: languageCode
}

@Composable
internal fun ChangeCourseScreen(state: CourseUiState, actions: ScreenActions, active: Course?, progress: Map<String, CourseProgress>,
    switching: Boolean, error: String?, onSwitch: (String, Course?) -> Unit, onRetry: () -> Unit) {
    val choices = listOf("zh", "en").flatMap { language ->
        val courses = state.enrollments.filter { it.languageCode == language }
        if (courses.isEmpty() && state.loaded && state.error == null) listOf(StudyChoice(language, null))
        else courses.map { StudyChoice(language, it) }
    }
    val currentKey = active?.id ?: state.learningLanguage
    var pickedKey by rememberSaveable(currentKey) { mutableStateOf<String?>(null) }
    val picked = choices.firstOrNull { it.key == (pickedKey ?: currentKey) }
    StudyScreen(topPadding = 12, footer = picked?.let { choice ->
        {
            val title = choice.course?.title ?: languageName(choice.languageCode)
            StudyButton(stringResource(R.string.course_switch_to, title), { onSwitch(choice.languageCode, choice.course) },
                enabled = choice.key != currentKey, loading = switching)
        }
    }) {
        V2TopBar(stringResource(R.string.v2_course_05_001), stringResource(R.string.home_switch_course), actions.back)
        CatalogStatus(state, onRetry, empty = false, enrolledOnly = true)
        OperationStatus(error, null)
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            choices.forEach { choice ->
                val course = choice.course
                val current = choice.key == currentKey
                val selected = choice.key == picked?.key
                val count = course?.let { progress[it.id] }?.let {
                    stringResource(R.string.learning_roadmap_completed, it.completedLessons, it.totalLessons)
                }
                val details = listOfNotNull(
                    stringResource(R.string.course_switch_current).takeIf { current },
                    if (course == null) stringResource(R.string.course_switch_no_enrollment) else count ?: course.level
                ).filter { it.isNotBlank() }.joinToString(" · ")
                StudyPanel(modifier = Modifier.selectable(selected, enabled = !switching, role = Role.RadioButton) {
                    pickedKey = choice.key
                }, color = if (selected) StudyColor.BlueTint else StudyColor.Surface,
                    border = if (selected) StudyColor.Blue else StudyColor.Border,
                    horizontalPadding = 16, verticalPadding = 12) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 42.dp), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(32.dp).background((if (selected) StudyColor.Blue else StudyColor.Track).resolve(), CircleShape),
                            contentAlignment = Alignment.Center) {
                            StudyText(if (choice.languageCode == "en") "EN" else "中", size = 14,
                                lineHeight = 20, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                        }
                        Column(Modifier.weight(1f)) {
                            StudyText(course?.title ?: languageName(choice.languageCode), size = 16,
                                lineHeight = 22, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                            if (details.isNotBlank()) StudyText(details, size = 13, lineHeight = 18, color = StudyColor.Muted)
                        }
                    }
                }
            }
        }
        V2Part(CourseRoutes.SwitchCourse, "Row / Khám phá khóa mới", Modifier.fillMaxWidth(), actions = actions)
    }
}

@Composable
fun CourseDetailsScreen(state: CourseUiState, actions: ScreenActions, onEnroll: () -> Unit,
    onLessons: (String?) -> Unit, onRetry: () -> Unit, lessons: List<Lesson>? = null) {
    val course = state.selected
    val enrolled = course != null && state.enrollments.any { it.id == course.id }
    val ready = course != null && (enrolled || state.loaded && state.error == null)
    val ielts = course?.languageCode == "en"
    StudyScreen(topPadding = 12, footer = if (course == null) null else ({
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StudyButton(stringResource(when {
                state.enrolling -> R.string.remote_enrolling
                enrolled -> R.string.remote_view_lessons
                ielts -> R.string.v2_course_03_017
                else -> R.string.remote_enroll
            }), { if (enrolled) onLessons(null) else onEnroll() }, enabled = ready, loading = state.enrolling)
            if (!ielts && !enrolled) StudyButton(stringResource(R.string.remote_view_lessons), { onLessons(null) },
                background = StudyColor.Surface, border = StudyColor.Outline, enabled = !state.enrolling)
        }
    })) {
        V2TopBar(stringResource(R.string.v2_course_02_001),
            course?.let { if (ielts || it.level.isBlank()) it.title else it.level }
                ?: stringResource(R.string.remote_course_details), actions.back)
        if (course == null && state.detailError == null)
            repeat(2) { StudySkeleton(lines = 2, description = stringResource(R.string.remote_loading_courses)) }
        RequestStatus(false, state.detailError, stringResource(R.string.remote_retry), onRetry)
        RequestStatus(false, state.error, stringResource(R.string.remote_retry), onRetry)
        RefreshStatus(state, onRetry)
        course?.let {
            StudyText(it.title, size = 26, lineHeight = 34)
            if (it.level.isNotBlank()) StudyText(it.level, size = 15, lineHeight = 22)
            val courseProgress = state.progress?.takeIf { progress -> progress.courseId == it.id }
            val count = lessons?.size ?: courseProgress?.totalLessons
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                V2StatTile(
                    if (count == null) stringResource(R.string.course_unit_total, state.units.size)
                    else stringResource(if (ielts) R.string.course_ielts_total else R.string.course_lesson_total, count),
                    if (count != null && ielts) stringResource(R.string.course_unit_total, state.units.size) else "",
                    "5ccc1.svg", Modifier.weight(1f))
                if (!ielts && count != null) V2StatTile(stringResource(R.string.course_unit_total, state.units.size),
                    "", "38df2.svg", Modifier.weight(1f))
            }
            courseProgress?.let { progress -> CourseCompletion(progress) }
            RequestStatus(false, state.progressError, stringResource(R.string.remote_retry), onRetry)
            if (state.detailLoaded && state.units.isEmpty())
                StudyText(stringResource(R.string.remote_no_units), color = StudyColor.Muted)
            val byUnit = lessons?.groupBy(Lesson::unitId)
            state.units.forEachIndexed { index, unit ->
                CourseInfoCard(unit.title, stringResource(R.string.remote_unit_order, unit.order),
                    byUnit?.get(unit.id)?.joinToString(" · ") { item -> item.title }.orEmpty(),
                    if (index == 0) "24db7.svg" else "38df2.svg",
                    if (index == 0) StudyColor.Highlight else StudyColor.Track, accent = index == 0,
                    onClick = { onLessons(unit.id) })
            }
        }
    }
}

@Composable
internal fun CourseInfoCard(title: String, label: String, subtitle: String, asset: String, tone: StudyColor,
    accent: Boolean, onClick: () -> Unit, content: @Composable ColumnScope.() -> Unit = {}) {
    val border = if (accent) StudyColor.Outline else StudyColor.Border
    val modifier = if (accent) Modifier.background(border.resolve(), RoundedCornerShape(16.dp)).padding(bottom = 2.dp)
        else Modifier
    StudyPanel(modifier = modifier, color = StudyColor.Surface, border = border,
        gap = 10, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            V2IconBadge(asset, tone)
            Column(Modifier.weight(1f)) {
                if (label.isNotBlank()) StudyText(label, size = 12, lineHeight = 17, weight = FontWeight.Bold, color = StudyColor.Muted)
                StudyText(title, size = 17, lineHeight = 23, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            }
        }
        if (subtitle.isNotBlank()) StudyText(subtitle, size = 14, lineHeight = 20)
        content()
    }
}

@Composable
private fun languageName(code: String) = stringResource(if (code == "en") R.string.personal_en else R.string.personal_zh)

@Composable
private fun CatalogStatus(state: CourseUiState, onRetry: () -> Unit, empty: Boolean, enrolledOnly: Boolean = false) {
    if (state.loading && !state.loaded)
        repeat(2) { StudySkeleton(lines = 1, description = stringResource(R.string.remote_loading_courses)) }
    RequestStatus(false, state.error, stringResource(R.string.remote_retry), onRetry)
    RefreshStatus(state, onRetry)
    if (state.loaded && state.error == null && empty) {
        StudyPanel(color = StudyColor.Surface) {
            StudyText(stringResource(if (enrolledOnly) R.string.remote_no_enrollments else R.string.remote_no_courses),
                weight = FontWeight.Bold)
        }
    }
}

@Composable
private fun RefreshStatus(state: CourseUiState, onRetry: () -> Unit) {
    val error = state.refreshError ?: return
    OperationStatus(error, null)
    StudyButton(stringResource(R.string.remote_retry), onRetry, enabled = !state.loading)
}
