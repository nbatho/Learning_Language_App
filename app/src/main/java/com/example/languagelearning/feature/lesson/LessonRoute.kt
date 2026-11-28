package com.example.languagelearning.feature.lesson

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.languagelearning.BuildConfig
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.navigation.ScreenArguments
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.Lesson
import com.example.languagelearning.feature.course.CourseRoute
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.course.StudyAccess
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.exercise.ExerciseRoute
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes
import com.example.languagelearning.feature.lesson.screens.*
import java.net.URI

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
    LaunchedEffect(lifecycleOwner, course, courseState.selected?.id, courseId, enrolled, isList) {
        if (isList && enrolled && courseId != null && courseState.selected?.id == courseId)
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) { course.loadProgress(courseId) }
    }
    StudyAccess(authenticated, actions) {
        when {
            isExercise -> ExerciseRoute(requireNotNull(lessonId), exercise, actions, lesson) { next ->
                onChooseLesson(next)
                val route = if (courseState.selected?.languageCode == "en") LessonRoutes.EnglishLesson else LessonRoutes.LessonOverview
                actions.replace("$route?courseId=${next.courseId}&lessonId=${next.id}")
            }
            courseId == null && lessonId == null -> CourseRoute(route, arguments, authenticated, course, actions, onChooseCourse)
            isList -> LessonListScreen(courseState.selected?.takeIf { it.id == courseId }, courseState.units, state, actions,
                courseState.detailLoading, courseState.detailError,
                onUnit = { unit -> courseId?.let { lesson.list(it, unit) } },
                onLesson = { item ->
                    onChooseLesson(item)
                    actions.navigate("${if (courseState.selected?.languageCode == "en") LessonRoutes.EnglishLesson else LessonRoutes.LessonOverview}?courseId=${item.courseId}&lessonId=${item.id}")
                }, onRetry = { courseId?.let { course.select(it, true); course.loadProgress(it); lesson.list(it, state.unitId, true) } },
                progress = courseState.progress?.takeIf { it.courseId == courseId }, progressError = courseState.progressError)
            else -> {
                val uriHandler = LocalUriHandler.current
                var mediaError by remember(lessonId) { mutableStateOf(false) }
                LessonContentScreen(state, actions, onRetry = { lessonId?.let { lesson.open(it, true) } },
                    onRetryProgress = { lessonId?.let { lesson.open(it) } },
                    onStartExercises = { state.lesson?.let { item ->
                        onChooseLesson(item)
                        actions.navigate("${if (courseState.selected?.languageCode == "en") LessonRoutes.NoteCompletion else LessonRoutes.ListeningQuestionUnselected}?courseId=${item.courseId}&lessonId=${item.id}")
                    } }, mediaError = if (mediaError) stringResource(R.string.remote_media_error) else null,
                    onMedia = { value ->
                        mediaError = runCatching {
                            val uri = URI(BuildConfig.API_BASE_URL).resolve(value)
                            require(uri.scheme in listOf("http", "https") && uri.userInfo == null)
                            uriHandler.openUri(uri.toString())
                        }.isFailure
                    }, onBackToLessons = actions.back)
            }
        }
    }
}
