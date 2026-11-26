package com.example.languagelearning.feature.course.screens

import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import com.example.languagelearning.feature.course.CourseCompletion
import com.example.languagelearning.feature.course.CourseUiState
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes

/** Hiển thị danh mục khóa học từ dữ liệu của tính năng. */
@Composable
fun CourseCatalogScreen(state: CourseUiState, actions: ScreenActions, enrolledOnly: Boolean,
    onCourse: (Course) -> Unit, onRetry: () -> Unit, showBack: Boolean = !enrolledOnly) {
    val language = state.learningLanguage
    val title = stringResource(if (enrolledOnly) R.string.remote_my_courses else R.string.remote_catalog)
    StudyScreen {
        if (!showBack) StudyHeader(stringResource(R.string.tab_course), title, stringResource(R.string.remote_course_subtitle))
        else V2TopBar(stringResource(R.string.tab_course), title, actions.back)
        StudyNavigationRow(stringResource(if (language == "en") R.string.personal_en else R.string.personal_zh),
            stringResource(R.string.personal_change_language_settings), { actions.navigate(ProfileRoutes.LearningPreferences) })
        // Placeholders only until the first catalog; a refresh of the one on screen is silent.
        if (state.loading && !state.loaded) repeat(3) { StudySkeleton(lines = 1, description = stringResource(R.string.remote_loading_courses)) }
        RequestStatus(false, state.error, stringResource(R.string.remote_retry), onRetry)
        RefreshStatus(state, onRetry)
        val courses = state.visibleCourses(enrolledOnly)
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
    // Opening the lessons of an enrolled course needs no fresh catalog; enrolling waits for it.
    val ready = state.loaded && state.error == null && !state.enrolling && course != null && (enrolled || !state.loading)
    StudyScreen(footer = if (course == null) null else ({
        StudyButton(stringResource(when {
            state.enrolling -> R.string.remote_enrolling
            enrolled -> R.string.remote_view_lessons
            else -> R.string.remote_enroll
        }), { if (enrolled) onLessons(null) else onEnroll() }, enabled = ready)
    })) {
        V2TopBar(stringResource(R.string.tab_course), stringResource(R.string.remote_course_details), actions.back)
        if (course == null && state.detailLoading) {
            StudySkeleton(lines = 3, description = stringResource(R.string.remote_loading_courses))
            repeat(2) { StudySkeleton(lines = 1) }
        }
        RequestStatus(false, state.detailError, stringResource(R.string.remote_retry), onRetry)
        RequestStatus(state.loading && !state.loaded, state.error, stringResource(R.string.remote_retry), onRetry,
            loadingMessage = stringResource(R.string.remote_loading_courses))
        RefreshStatus(state, onRetry)
        course?.let {
            StudyHeader(it.level, it.title, stringResource(R.string.remote_unit_count, state.units.size))
            state.progress?.takeIf { progress -> progress.courseId == it.id }?.let { progress -> CourseCompletion(progress) }
            OperationStatus(state.progressError, null)
            if (state.progressError != null) StudyButton(stringResource(R.string.remote_retry), onRetry)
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

/** A catalog on screen that could not be refreshed stays usable; the failure is only reported. */
@Composable
private fun RefreshStatus(state: CourseUiState, onRetry: () -> Unit) {
    val error = state.refreshError ?: return
    OperationStatus(error, null)
    StudyButton(stringResource(R.string.remote_retry), onRetry, enabled = !state.loading)
}
