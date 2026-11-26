package com.example.languagelearning.feature.course

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.navigation.ScreenArguments
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.feature.auth.navigation.AuthRoutes
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.course.screens.*
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes

@Composable
internal fun CourseRoute(route: String, arguments: ScreenArguments, authenticated: Boolean,
    viewModel: CourseViewModel, actions: ScreenActions, onChooseCourse: (Course) -> Unit) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, viewModel, authenticated, arguments.courseId) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (authenticated) {
                viewModel.load(force = true)
                arguments.courseId?.let { viewModel.select(it) }
            }
        }
    }
    val enrolled = state.enrollments.any { it.id == arguments.courseId }
    LaunchedEffect(lifecycleOwner, viewModel, state.selected?.id, enrolled) {
        if (enrolled) lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            state.selected?.id?.takeIf { it == arguments.courseId }?.let(viewModel::loadProgress)
        }
    }
    StudyAccess(authenticated, actions) {
        val catalog = route in setOf(CourseRoutes.ChooseCourse, CourseRoutes.MyCourses, CourseRoutes.SwitchCourse, CourseRoutes.MyCoursesIelts) ||
            (arguments.courseId == null && arguments.lessonId == null)
        if (catalog) CourseCatalogScreen(state, actions, enrolledOnly = route != CourseRoutes.ChooseCourse,
            showBack = route !in setOf(CourseRoutes.MyCourses, CourseRoutes.MyCoursesIelts),
            onCourse = { item ->
                onChooseCourse(item)
                val target = if (route in setOf(CourseRoutes.MyCourses, CourseRoutes.SwitchCourse, CourseRoutes.MyCoursesIelts)) lessonsRoute(item)
                    else courseDetailsRoute(item)
                actions.navigate("$target?courseId=${item.id}")
            }, onRetry = { viewModel.load(true) })
        else CourseDetailsScreen(state, actions, viewModel::enroll,
            onLessons = { unitId -> state.selected?.let { item ->
                onChooseCourse(item)
                actions.navigate("${lessonsRoute(item)}?courseId=${item.id}" + (unitId?.let { "&unitId=$it" } ?: ""))
            } }, onRetry = { arguments.courseId?.let { viewModel.select(it, true); viewModel.loadProgress(it) }; viewModel.load(true) })
    }
}

internal fun courseDetailsRoute(course: Course) = if (course.languageCode == "en") CourseRoutes.IeltsCourseDetail else CourseRoutes.HskCourseDetail
internal fun lessonsRoute(course: Course) = if (course.languageCode == "en") CourseRoutes.IeltsRoadmap else LessonRoutes.LessonRoadmap

/** The same study access prompt is used by the catalog, lessons and home. */
@Composable
internal fun StudyAccess(authenticated: Boolean, actions: ScreenActions, content: @Composable () -> Unit) {
    if (authenticated) content()
    else StudyScreen {
        V2TopBar(stringResource(R.string.tab_course), stringResource(R.string.remote_catalog), actions.back)
        StudyText(stringResource(R.string.remote_sign_in_courses))
        StudyButton(stringResource(R.string.remote_sign_in), { actions.navigate(AuthRoutes.Login) })
    }
}
