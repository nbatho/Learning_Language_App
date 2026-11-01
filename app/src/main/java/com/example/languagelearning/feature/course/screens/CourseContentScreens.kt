package com.example.languagelearning.feature.course.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import com.example.languagelearning.feature.course.CourseUiState
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

/** Hiển thị danh mục khóa học từ dữ liệu của tính năng. */
@Composable
fun CourseCatalogScreen(state: CourseUiState, actions: ScreenActions, enrolledOnly: Boolean,
    initialLanguage: String? = null, onCourse: (Course) -> Unit, onRetry: () -> Unit) {
    var language by rememberSaveable(initialLanguage, enrolledOnly) { mutableStateOf(initialLanguage) }
    val title = stringResource(if (enrolledOnly) R.string.remote_my_courses else R.string.remote_catalog)
    StudyScreen {
        if (enrolledOnly) StudyHeader(stringResource(R.string.tab_course), title, stringResource(R.string.remote_course_subtitle))
        else V2TopBar(stringResource(R.string.tab_course), title, actions.back)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = language == null, onClick = { language = null }, label = { StudyText(stringResource(R.string.remote_all), size = 14) })
            state.languages.forEach { item ->
                FilterChip(selected = language == item.code, onClick = { language = item.code }, label = { StudyText(item.name, size = 14) })
            }
        }
        RequestStatus(state.loading, state.error, stringResource(R.string.remote_retry), onRetry,
            loadingMessage = stringResource(R.string.remote_loading_courses))
        val courses = (if (enrolledOnly) state.enrollments else state.courses).filter { language == null || it.languageCode == language }
        if (!state.loading && state.error == null && state.loaded && courses.isEmpty()) {
            StudyPanel(color = StudyColor.Surface) {
                StudyText(stringResource(if (enrolledOnly) R.string.remote_no_enrollments else R.string.remote_no_courses), weight = FontWeight.Bold)
            }
        }
        courses.forEach { course ->
            V2ActionRow(course.title, course.level, "87bd7.svg", { onCourse(course) },
                tone = if (course.languageCode == "en") StudyColor.BlueTint else StudyColor.Highlight)
        }
        if (enrolledOnly) {
            StudyButton(stringResource(R.string.remote_find_courses), { actions.navigate(CourseRoutes.ChooseCourse) })
            StudyNavigationRow(stringResource(R.string.redesign_practice_title), stringResource(R.string.redesign_practice_description),
                { actions.navigate(if (language == "en") PracticeRoutes.IeltsPractice else PracticeRoutes.PracticeHome) })
            StudyNavigationRow(stringResource(R.string.redesign_assessment_title), stringResource(R.string.redesign_assessment_description),
                { actions.navigate(AssessmentRoutes.AssessmentHome) })
        }
    }
}

@Composable
fun CourseDetailsScreen(state: CourseUiState, actions: ScreenActions, onEnroll: () -> Unit,
    onLessons: (String?) -> Unit, onRetry: () -> Unit) {
    val course = state.selected
    val enrolled = course != null && state.enrollments.any { it.id == course.id }
    val ready = state.loaded && !state.loading && state.error == null && !state.enrolling && !state.detailLoading
    StudyScreen(footer = if (course == null) null else ({
        StudyButton(stringResource(when {
            state.enrolling -> R.string.remote_enrolling
            enrolled -> R.string.remote_view_lessons
            else -> R.string.remote_enroll
        }), { if (enrolled) onLessons(null) else onEnroll() }, enabled = ready)
    })) {
        V2TopBar(stringResource(R.string.tab_course), stringResource(R.string.remote_course_details), actions.back)
        RequestStatus(state.detailLoading, state.detailError, stringResource(R.string.remote_retry), onRetry)
        RequestStatus(state.loading, state.error, stringResource(R.string.remote_retry), onRetry,
            loadingMessage = stringResource(R.string.remote_loading_courses))
        course?.let {
            StudyHeader(it.level, it.title, stringResource(R.string.remote_unit_count, state.units.size))
            StudyText(stringResource(R.string.remote_course_units), size = 20, weight = FontWeight.ExtraBold)
            if (state.units.isEmpty()) StudyText(stringResource(R.string.remote_no_units), color = StudyColor.Muted)
            if (!enrolled) StudyText(stringResource(R.string.remote_enroll_before_lessons), color = StudyColor.Muted)
            state.units.forEach { unit ->
                if (enrolled && ready) {
                    V2ActionRow(unit.title, stringResource(R.string.remote_unit_order, unit.order), "87bd7.svg", { onLessons(unit.id) })
                } else StudyPanel(color = StudyColor.Surface) {
                    StudyText(unit.title, weight = FontWeight.Bold)
                    StudyText(stringResource(R.string.remote_unit_order, unit.order), color = StudyColor.Muted)
                }
            }
        }
    }
}
