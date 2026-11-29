package com.example.languagelearning.feature.home.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.Lesson
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.feature.home.HomeDashboardViewModel
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.home.HomeRoute


object HomeRoutes {
    const val Home = "HOME-01"
    const val HomeIelts = "HOME-02"
}

val homeScreens = listOf(
    ScreenDefinition(route = HomeRoutes.Home, feature = "home", showBottomBar = true),
    ScreenDefinition(route = HomeRoutes.HomeIelts, feature = "home", showBottomBar = true),
)

internal fun homeDestinations(viewModel: CourseViewModel, user: User?, home: HomeDashboardViewModel,
    reviewEnabled: Boolean, plannerEnabled: Boolean, onChooseCourse: (Course) -> Unit,
    onChooseLesson: (Lesson) -> Unit) = homeScreens.map { screen ->
    screen.copy(destination = { actions, arguments ->
        HomeRoute(arguments.courseId, user, viewModel, home, reviewEnabled, plannerEnabled, actions, onChooseCourse, onChooseLesson)
    })
}
