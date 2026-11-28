package com.example.languagelearning.feature.lesson

import androidx.compose.runtime.*
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.languagelearning.core.ui.components.rememberRemoteAudio
import com.example.languagelearning.core.ui.components.StudyButton
import com.example.languagelearning.core.ui.components.StudyScreen
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.components.RequestStatus
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.navigation.ScreenArguments
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.Lesson
import com.example.languagelearning.domain.model.LessonProgress
import com.example.languagelearning.feature.course.CourseRoute
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.course.StudyAccess
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.exercise.ExerciseRoute
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import com.example.languagelearning.feature.exercise.objectiveExerciseType
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes
import com.example.languagelearning.feature.lesson.navigation.lessonOverviewRoute
import com.example.languagelearning.feature.lesson.screens.*

@Composable
internal fun LessonRoute(route: String, arguments: ScreenArguments, authenticated: Boolean,
    course: CourseViewModel, lesson: LessonViewModel, exercise: ExerciseViewModel,
    actions: ScreenActions, onChooseCourse: (Course) -> Unit, onChooseLesson: (Lesson) -> Unit,
    objectivePractice: Boolean = false) {
    val courseId = arguments.courseId
    val lessonId = arguments.lessonId
    val isExercise = lessonId != null && (objectivePractice || route in setOf(LessonRoutes.ListeningQuestionUnselected, LessonRoutes.ListeningQuestionSelected, LessonRoutes.LessonResult, LessonRoutes.NoteCompletion))
    val isList = route == CourseRoutes.IeltsRoadmap || lessonId == null
    val courseState by course.state.collectAsStateWithLifecycle()
    val state by lesson.state.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, course, lesson, route, courseId, lessonId, arguments.unitId, authenticated) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (authenticated) {
                course.load()
                if (courseId != null) course.select(courseId)
                if (isList && courseId != null) lesson.list(courseId, arguments.unitId)
                if (!isExercise && lessonId != null) lesson.open(lessonId)
            }
        }
    }
    val enrolled = courseState.enrollments.any { it.id == courseId }
    val selectedCourse = courseState.selected?.takeIf { it.id == courseId }
    val ielts = route in setOf(CourseRoutes.IeltsRoadmap, LessonRoutes.EnglishLesson) || selectedCourse?.languageCode == "en"
    LaunchedEffect(lifecycleOwner, course, courseState.selected?.id, courseId, enrolled, isList) {
        if (isList && enrolled && courseId != null && courseState.selected?.id == courseId)
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) { course.loadProgress(courseId) }
    }
    StudyAccess(authenticated, actions) {
        when {
            isExercise -> ExerciseRoute(requireNotNull(lessonId), exercise, actions, lesson, arguments.exerciseId,
                objectiveExerciseType(route)) { next ->
                onChooseLesson(next)
                actions.replace(lessonOverviewRoute(next, courseState.selected?.languageCode == "en"))
            }
            objectivePractice && courseId == null && lessonId == null -> StudyScreen {
                V2TopBar(stringResource(R.string.exercise_title), stringResource(R.string.remote_lessons), actions.back)
                RequestStatus(courseState.loading, courseState.error, stringResource(R.string.remote_retry), { course.load(true) })
                if (courseState.loaded && courseState.error == null) {
                    StudyText(stringResource(R.string.assessment_no_course))
                    StudyButton(stringResource(R.string.remote_find_courses), { actions.navigate(CourseRoutes.ChooseCourse) })
                }
            }
            courseId == null && lessonId == null -> CourseRoute(route, arguments, authenticated, course, actions, onChooseCourse)
            isList -> {
                val list = state.takeIf { it.courseId == courseId } ?: LessonUiState(loading = true)
                var progress by remember(courseId, list.lessons, enrolled) { mutableStateOf(emptyMap<String, LessonProgress>()) }
                var retry by remember(courseId) { mutableIntStateOf(0) }
                LaunchedEffect(lifecycleOwner, list.lessons, enrolled, retry, courseId) {
                    if (enrolled) lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                        lesson.roadmapProgress(list.lessons) { progress = it }
                    }
                }
                LessonListScreen(selectedCourse, courseState.units.takeIf { selectedCourse != null }.orEmpty(), list, actions,
                    courseState.detailLoading, courseState.detailError, ielts = ielts, lessonProgress = progress,
                    onUnit = { unit -> courseId?.let { lesson.list(it, unit) } },
                    onLesson = { item ->
                        onChooseLesson(item)
                        if (objectivePractice) actions.navigate("$route?courseId=${item.courseId}&lessonId=${item.id}")
                        else actions.navigate(lessonOverviewRoute(item, ielts))
                    }, onRetry = { courseId?.let { course.select(it, true); course.loadProgress(it); lesson.list(it, list.unitId, true); retry++ } },
                    progress = courseState.progress?.takeIf { it.courseId == courseId },
                    progressError = courseState.progressError.takeIf { selectedCourse != null })
            }
            else -> {
                var mediaError by remember(lessonId) { mutableStateOf(false) }
                val playAudio = rememberRemoteAudio { mediaError = true }
                val detail = state.takeIf { it.lesson?.id == lessonId || it.lesson == null }
                    ?: LessonUiState(detailLoading = true)
                LessonContentScreen(detail, actions, ielts = ielts, course = selectedCourse,
                    unit = courseState.units.firstOrNull { it.id == detail.lesson?.unitId },
                    onRetry = { lessonId?.let { lesson.open(it, true) } },
                    onRetryProgress = { lessonId?.let { lesson.open(it) } },
                    onStartExercises = { detail.lesson?.let { item ->
                        onChooseLesson(item)
                        actions.navigate("${if (ielts) LessonRoutes.NoteCompletion else LessonRoutes.ListeningQuestionUnselected}?courseId=${item.courseId}&lessonId=${item.id}")
                    } }, mediaError = if (mediaError) stringResource(R.string.remote_media_error) else null,
                    onPlayAudio = { value -> mediaError = false; playAudio(value) })
            }
        }
    }
}
