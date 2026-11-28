package com.example.languagelearning.feature.course

import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.navigation.ScreenArguments
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.CourseProgress
import com.example.languagelearning.feature.auth.navigation.AuthRoutes
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.course.screens.*
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes
import com.example.languagelearning.feature.lesson.LessonViewModel
import com.example.languagelearning.feature.home.HomeDashboardViewModel
import com.example.languagelearning.feature.home.navigation.HomeRoutes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
internal fun CourseRoute(route: String, arguments: ScreenArguments, authenticated: Boolean,
    viewModel: CourseViewModel, actions: ScreenActions, onChooseCourse: (Course) -> Unit,
    lesson: LessonViewModel? = null, home: HomeDashboardViewModel? = null,
    onSwitchLanguage: suspend (String) -> Unit = {}) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    val lessons = lesson?.state?.collectAsStateWithLifecycle()?.value
    val dashboard = home?.state?.collectAsStateWithLifecycle()?.value
    val activeCourse = state.homeCourse(state.learningLanguage, arguments.courseId)
    val activeDashboard = dashboard?.dashboard?.takeIf { dashboard.key?.courseId == activeCourse?.id }
    val detailId = arguments.courseId?.takeIf {
        route in setOf(CourseRoutes.HskCourseDetail, CourseRoutes.IeltsCourseDetail)
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, viewModel, authenticated, detailId, lesson) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (authenticated) {
                viewModel.load(force = true)
                detailId?.let {
                    viewModel.select(it)
                    lesson?.list(it)
                }
            }
        }
    }
    val enrolled = state.enrollments.any { it.id == detailId }
    LaunchedEffect(lifecycleOwner, viewModel, state.selected?.id, enrolled, detailId) {
        if (enrolled) lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            state.selected?.id?.takeIf { it == detailId }?.let(viewModel::loadProgress)
        }
    }
    StudyAccess(authenticated, actions) {
        val catalog = route in setOf(CourseRoutes.ChooseCourse, CourseRoutes.MyCourses, CourseRoutes.SwitchCourse, CourseRoutes.MyCoursesIelts) ||
            (arguments.courseId == null && arguments.lessonId == null)
        if (route == CourseRoutes.SwitchCourse) {
            val scope = rememberCoroutineScope()
            var switching by remember { mutableStateOf(false) }
            var error by remember { mutableStateOf<String?>(null) }
            var switchProgress by remember(state.enrollments) { mutableStateOf(emptyMap<String, CourseProgress>()) }
            LaunchedEffect(lifecycleOwner, state.enrollments) {
                lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                    state.enrollments.forEach { enrolledCourse ->
                        launch {
                            val progress = try { viewModel.progressFor(enrolledCourse.id) }
                            catch (cancelled: CancellationException) { throw cancelled }
                            catch (_: Exception) { null }
                            if (progress != null) switchProgress = switchProgress + (enrolledCourse.id to progress)
                        }
                    }
                }
            }
            val activeProgress = activeDashboard?.progress?.value
            val progressByCourse = if (activeProgress == null) switchProgress
                else mapOf(activeProgress.courseId to activeProgress) + switchProgress
            ChangeCourseScreen(state, actions, activeCourse, progressByCourse, switching, error,
                onSwitch = { item ->
                    if (!switching) {
                        if (item.languageCode == state.learningLanguage) {
                            onChooseCourse(item)
                            actions.navigate(HomeRoutes.Home)
                        } else {
                            switching = true
                            error = null
                            scope.launch {
                                try {
                                    onSwitchLanguage(item.languageCode)
                                    onChooseCourse(item)
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (failure: Exception) {
                                    error = errorMessage(failure)
                                } finally {
                                    switching = false
                                }
                            }
                        }
                    }
                }, onRetry = { viewModel.load(true) })
        } else if (catalog) CourseCatalogScreen(state, actions, enrolledOnly = route != CourseRoutes.ChooseCourse,
            showBack = route !in setOf(CourseRoutes.MyCourses, CourseRoutes.MyCoursesIelts),
            activeCourse = activeCourse, progress = activeDashboard?.progress?.value,
            nextLesson = activeDashboard?.nextLesson?.value,
            onCourse = { item ->
                onChooseCourse(item)
                val target = if (route in setOf(CourseRoutes.MyCourses, CourseRoutes.MyCoursesIelts)) lessonsRoute(item)
                    else courseDetailsRoute(item)
                actions.navigate("$target?courseId=${item.id}")
            }, onRetry = { viewModel.load(true) })
        else CourseDetailsScreen(if (state.selected?.id == detailId) state else state.copy(
            selected = null, units = emptyList(), progress = null), actions, viewModel::enroll,
            lessons = lessons?.takeIf { it.courseId == detailId && it.unitId == null && it.loaded }?.lessons,
            onLessons = { unitId -> state.selected?.takeIf { it.id == detailId }?.let { item ->
                onChooseCourse(item)
                actions.navigate("${lessonsRoute(item)}?courseId=${item.id}" + (unitId?.let { "&unitId=$it" } ?: ""))
            } }, onRetry = {
                detailId?.let { viewModel.select(it, true); viewModel.loadProgress(it); lesson?.list(it, force = true) }
                viewModel.load(true)
            })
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
