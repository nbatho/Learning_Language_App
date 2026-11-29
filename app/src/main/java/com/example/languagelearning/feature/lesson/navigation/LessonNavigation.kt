package com.example.languagelearning.feature.lesson.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.Lesson
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import com.example.languagelearning.feature.lesson.LessonRoute
import com.example.languagelearning.feature.lesson.LessonViewModel


object LessonRoutes {
    const val LessonRoadmap = "LESSON-01"
    const val LessonOverview = "LESSON-02"
    const val ListeningQuestionUnselected = "LESSON-03"
    const val ListeningQuestionSelected = "LESSON-04"
    const val LessonResult = "LESSON-05"
    const val GrammarExplanation = "LESSON-06"
    const val EnglishLesson = "LESSON-07"
    const val NextLessons = "LESSON-08"
    const val LeaveLesson = "LESSON-09"
    const val NoteCompletion = "LESSON-10"
}

internal fun lessonOverviewRoute(lesson: Lesson, ielts: Boolean): String {
    val route = if (ielts) LessonRoutes.EnglishLesson else LessonRoutes.LessonOverview
    return "$route?courseId=${lesson.courseId}&lessonId=${lesson.id}"
}

val lessonScreens = listOf(
    ScreenDefinition(route = LessonRoutes.LessonRoadmap, feature = "lesson", showBottomBar = true),
    ScreenDefinition(route = LessonRoutes.LessonOverview, feature = "lesson", showBottomBar = false),
    ScreenDefinition(route = LessonRoutes.ListeningQuestionUnselected, feature = "lesson", showBottomBar = false),
    ScreenDefinition(route = LessonRoutes.ListeningQuestionSelected, feature = "lesson", showBottomBar = false),
    ScreenDefinition(route = LessonRoutes.LessonResult, feature = "lesson", showBottomBar = false),
    ScreenDefinition(route = LessonRoutes.GrammarExplanation, feature = "lesson", showBottomBar = false),
    ScreenDefinition(route = LessonRoutes.EnglishLesson, feature = "lesson", showBottomBar = false),
    ScreenDefinition(route = LessonRoutes.NextLessons, feature = "lesson", showBottomBar = true),
    ScreenDefinition(route = LessonRoutes.LeaveLesson, feature = "lesson", showBottomBar = false),
    ScreenDefinition(route = LessonRoutes.NoteCompletion, feature = "lesson", showBottomBar = false),
)

fun lessonDestinations(course: CourseViewModel, lesson: LessonViewModel, exercise: ExerciseViewModel,
    authenticated: Boolean, onChooseCourse: (Course) -> Unit, onChooseLesson: (Lesson) -> Unit) = lessonScreens.map { screen ->
    screen.copy(destination = { actions, arguments ->
        LessonRoute(screen.route, arguments, authenticated, course, lesson, exercise, actions, onChooseCourse, onChooseLesson)
    })
}
