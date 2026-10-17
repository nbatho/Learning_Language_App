package com.example.languagelearning.app.navigation

import androidx.compose.runtime.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.BuildConfig
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.course.screens.*
import com.example.languagelearning.feature.lesson.LessonViewModel
import com.example.languagelearning.feature.lesson.screens.*
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import com.example.languagelearning.feature.exercise.screens.ExerciseScreen
import com.example.languagelearning.domain.model.Lesson
import java.net.URI

@Composable
internal fun LearningScreen(route: String, courseId: String?, lessonId: String?, unitId: String?,
    authenticated: Boolean, userName: String, course: CourseViewModel, lesson: LessonViewModel,
    exercise: ExerciseViewModel, actions: ScreenActions, onChooseCourse: (Course) -> Unit,
    onChooseLesson: (Lesson) -> Unit) {
    val c by course.state.collectAsStateWithLifecycle()
    val l by lesson.state.collectAsStateWithLifecycle()
    val e by exercise.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    var mediaError by remember(lessonId) { mutableStateOf(false) }
    val isCatalog = route in setOf("COURSE-01", "COURSE-04", "COURSE-05", "COURSE-06")
    val isExercise = lessonId != null && (isObjectivePracticeRoute(route) || route in setOf("LESSON-03", "LESSON-04", "LESSON-05", "LESSON-10"))
    val isList = route == "COURSE-07" || ((route.startsWith("LESSON-") || isObjectivePracticeRoute(route)) && lessonId == null)
    LaunchedEffect(route, courseId, lessonId, unitId, authenticated) {
        if (authenticated) {
            course.load()
            if (courseId != null) course.select(courseId)
            if (isList && courseId != null) lesson.list(courseId, unitId)
            if (isExercise) exercise.open(lessonId)
            else if (lessonId != null) lesson.open(lessonId, true)
        }
    }
    fun courseRoute(item: Course) = if (item.languageCode == "en") "COURSE-03" else "COURSE-02"
    fun lessonsRoute(item: Course) = if (item.languageCode == "en") "COURSE-07" else "LESSON-01"
    fun select(item: Course, openLessons: Boolean) {
        onChooseCourse(item)
        actions.navigate("${if (openLessons) lessonsRoute(item) else courseRoute(item)}?courseId=${item.id}")
    }
    if (!authenticated) {
        StudyScreen {
            V2TopBar(stringResource(R.string.tab_course), stringResource(R.string.remote_catalog), actions.back)
            StudyText(stringResource(R.string.remote_sign_in_courses))
            StudyButton(stringResource(R.string.remote_sign_in), { actions.navigate("AUTH-05") })
        }
        return
    }
    when {
        isExercise -> ExerciseScreen(e, exercise::select, exercise::submit, exercise::next,
            exercise::retryQuestion, exercise::synchronize, exercise::restart, exercise::togglePinyin, actions.back)
        route.startsWith("HOME-") -> V2Screen(route, actions, V2Bindings(
            texts = mapOf("Chào buổi sáng, An" to stringResource(R.string.remote_greeting, userName)),
            slots = mapOf(
                "Course switch" to { StudyText(c.selected?.title ?: stringResource(R.string.remote_my_courses),
                    modifier = Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) { actions.navigate("COURSE-05") },
                    size = 13, lineHeight = 18, color = StudyColor.Muted) },
                "link:LESSON-02 / Hero" to {
                    val selected = c.enrollments.firstOrNull { it.id == courseId }
                    V2ActionRow(selected?.title ?: stringResource(R.string.remote_my_courses),
                        selected?.level ?: stringResource(R.string.remote_course_subtitle), "87bd7.svg",
                        { if (selected != null) select(selected, true) else actions.navigate("COURSE-04") })
                }
            ), handlers = mapOf("Course switch" to { actions.navigate("COURSE-05") })))
        isCatalog || (courseId == null && lessonId == null) -> CourseCatalogScreen(c, actions,
            enrolledOnly = route != "COURSE-01", initialLanguage = when (route) {
                "COURSE-04", "COURSE-02" -> "zh"
                "COURSE-06", "COURSE-03" -> "en"
                else -> null
            }, onCourse = { select(it, route in setOf("COURSE-04", "COURSE-05", "COURSE-06")) },
            onRetry = { course.load(true) })
        route == "COURSE-02" || route == "COURSE-03" -> CourseDetailsScreen(c, actions, course::enroll,
            onLessons = { selectedUnit -> c.selected?.let { item ->
                onChooseCourse(item)
                actions.navigate("${lessonsRoute(item)}?courseId=${item.id}" + (selectedUnit?.let { "&unitId=$it" } ?: ""))
            } }, onRetry = { courseId?.let { course.select(it, true) }; course.load(true) })
        isList -> LessonListScreen(c.selected?.takeIf { it.id == courseId }, c.units, l, actions,
            c.detailLoading, c.detailError, onUnit = { unit -> courseId?.let { lesson.list(it, unit) } },
            onLesson = { item ->
                onChooseLesson(item)
                actions.navigate("${if (c.selected?.languageCode == "en") "LESSON-07" else "LESSON-02"}?courseId=${item.courseId}&lessonId=${item.id}")
            },
            onRetry = { courseId?.let { course.select(it, true); lesson.list(it, l.unitId, true) } })
        else -> {
            LessonContentScreen(l, actions, onRetry = { lessonId?.let { lesson.open(it, true) } },
                onStartExercises = { l.lesson?.let { item ->
                    onChooseLesson(item)
                    actions.navigate("${if (c.selected?.languageCode == "en") "LESSON-10" else "LESSON-03"}?courseId=${item.courseId}&lessonId=${item.id}")
                } },
                mediaError = if (mediaError) stringResource(R.string.remote_media_error) else null,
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
