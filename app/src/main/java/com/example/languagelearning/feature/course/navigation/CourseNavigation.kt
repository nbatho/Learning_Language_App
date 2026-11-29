package com.example.languagelearning.feature.course.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.Lesson
import com.example.languagelearning.feature.course.CourseRoute
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.course.screens.*
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import com.example.languagelearning.feature.lesson.LessonRoute
import com.example.languagelearning.feature.lesson.LessonViewModel
import com.example.languagelearning.feature.home.HomeDashboardViewModel


object CourseRoutes {
    const val ChooseCourse = "COURSE-01"
    const val HskCourseDetail = "COURSE-02"
    const val IeltsCourseDetail = "COURSE-03"
    const val MyCourses = "COURSE-04"
    const val SwitchCourse = "COURSE-05"
    const val MyCoursesIelts = "COURSE-06"
    const val IeltsRoadmap = "COURSE-07"
}

val courseScreens = listOf(
    ScreenDefinition(route = CourseRoutes.ChooseCourse, title = "Bạn muốn học gì?", feature = "course", showBottomBar = false) { ChooseCourseScreen(it) },
    ScreenDefinition(route = CourseRoutes.HskCourseDetail, title = "HSK 3.0 Nền tảng cấp 1", feature = "course", showBottomBar = false) { HskCourseDetailScreen(it) },
    ScreenDefinition(route = CourseRoutes.IeltsCourseDetail, title = "IELTS Academic", feature = "course", showBottomBar = false) { IeltsCourseDetailScreen(it) },
    ScreenDefinition(route = CourseRoutes.MyCourses, title = "Khóa học của bạn", feature = "course", showBottomBar = true) { MyCoursesScreen(it) },
    ScreenDefinition(route = CourseRoutes.SwitchCourse, title = "Chuyển khóa học", feature = "course", showBottomBar = false) { SwitchCourseScreen(it) },
    ScreenDefinition(route = CourseRoutes.MyCoursesIelts, title = "Khóa học của bạn", feature = "course", showBottomBar = true) { MyCoursesScreen(it, ielts = true) },
    ScreenDefinition(route = CourseRoutes.IeltsRoadmap, title = "Lộ trình IELTS", feature = "course", showBottomBar = false) { IeltsRoadmapScreen(it) },
)

internal fun courseDestinations(course: CourseViewModel, lesson: LessonViewModel, exercise: ExerciseViewModel,
    authenticated: Boolean, onChooseCourse: (Course) -> Unit, onChooseLesson: (Lesson) -> Unit,
    home: HomeDashboardViewModel, onSwitchLanguage: suspend (String) -> Unit) = courseScreens.map { screen ->
    screen.copy(destination = { actions, arguments ->
        if (screen.route == CourseRoutes.IeltsRoadmap) LessonRoute(screen.route, arguments, authenticated, course, lesson,
            exercise, actions, onChooseCourse, onChooseLesson)
        else CourseRoute(screen.route, arguments, authenticated, course, actions, onChooseCourse, lesson, home, onSwitchLanguage)
    })
}
