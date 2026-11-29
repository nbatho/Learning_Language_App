package com.example.languagelearning.feature.course.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.Lesson
import com.example.languagelearning.feature.course.CourseRoute
import com.example.languagelearning.feature.course.CourseViewModel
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
    ScreenDefinition(route = CourseRoutes.ChooseCourse, feature = "course", showBottomBar = false),
    ScreenDefinition(route = CourseRoutes.HskCourseDetail, feature = "course", showBottomBar = false),
    ScreenDefinition(route = CourseRoutes.IeltsCourseDetail, feature = "course", showBottomBar = false),
    ScreenDefinition(route = CourseRoutes.MyCourses, feature = "course", showBottomBar = true),
    ScreenDefinition(route = CourseRoutes.SwitchCourse, feature = "course", showBottomBar = false),
    ScreenDefinition(route = CourseRoutes.MyCoursesIelts, feature = "course", showBottomBar = true),
    ScreenDefinition(route = CourseRoutes.IeltsRoadmap, feature = "course", showBottomBar = false),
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
