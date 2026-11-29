package com.example.languagelearning.feature.lesson.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.Lesson
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import com.example.languagelearning.feature.lesson.LessonRoute
import com.example.languagelearning.feature.lesson.LessonViewModel
import com.example.languagelearning.feature.lesson.screens.*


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
    ScreenDefinition(route = LessonRoutes.LessonRoadmap, title = "Lộ trình của bạn", feature = "lesson", showBottomBar = true) { LessonRoadmapScreen(it) },
    ScreenDefinition(route = LessonRoutes.LessonOverview, title = "Chào hỏi mỗi ngày", feature = "lesson", showBottomBar = false) { LessonOverviewScreen(it) },
    ScreenDefinition(route = LessonRoutes.ListeningQuestionUnselected, title = "Nghe và chọn nghĩa", feature = "lesson", showBottomBar = false) { ListeningQuestionScreen(it, state = ListeningAnswerState.Unselected) },
    ScreenDefinition(route = LessonRoutes.ListeningQuestionSelected, title = "Câu trả lời đã chọn", feature = "lesson", showBottomBar = false) { ListeningQuestionScreen(it, state = ListeningAnswerState.Selected) },
    ScreenDefinition(route = LessonRoutes.LessonResult, title = "Bạn đã làm tốt!", feature = "lesson", showBottomBar = false) { LessonResultScreen(it) },
    ScreenDefinition(route = LessonRoutes.GrammarExplanation, title = "Hiểu thêm một chút", feature = "lesson", showBottomBar = false) { GrammarExplanationScreen(it) },
    ScreenDefinition(route = LessonRoutes.EnglishLesson, title = "Everyday conversations", feature = "lesson", showBottomBar = false) { EnglishLessonScreen(it) },
    ScreenDefinition(route = LessonRoutes.NextLessons, title = "Học tiếp mỗi ngày", feature = "lesson", showBottomBar = true) { NextLessonsScreen(it) },
    ScreenDefinition(route = LessonRoutes.LeaveLesson, title = "Tạm rời bài học?", feature = "lesson", showBottomBar = false) { LeaveLessonScreen(it) },
    ScreenDefinition(route = LessonRoutes.NoteCompletion, title = "Complete the notes", feature = "lesson", showBottomBar = false) { NoteCompletionScreen(it) },
)

fun lessonDestinations(course: CourseViewModel, lesson: LessonViewModel, exercise: ExerciseViewModel,
    authenticated: Boolean, onChooseCourse: (Course) -> Unit, onChooseLesson: (Lesson) -> Unit) = lessonScreens.map { screen ->
    screen.copy(destination = { actions, arguments ->
        LessonRoute(screen.route, arguments, authenticated, course, lesson, exercise, actions, onChooseCourse, onChooseLesson)
    })
}
