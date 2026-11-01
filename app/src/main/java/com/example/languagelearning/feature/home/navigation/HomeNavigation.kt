package com.example.languagelearning.feature.home.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.home.HomeRoute
import com.example.languagelearning.feature.home.screens.*


object HomeRoutes {
    const val Home = "HOME-01"
    const val HomeIelts = "HOME-02"
}

val homeScreens = listOf(
    ScreenDefinition(route = HomeRoutes.Home, title = "Chào buổi sáng, An", feature = "home", showBottomBar = true) { HomeScreen(it) },
    ScreenDefinition(route = HomeRoutes.HomeIelts, title = "Một bước gần hơn", feature = "home", showBottomBar = true) { HomeScreen(it, ielts = true) },
)

fun homeDestinations(viewModel: CourseViewModel, authenticated: Boolean, userName: String,
    learningLanguage: String = "zh",
    onChooseCourse: (Course) -> Unit) = homeScreens.map { screen ->
    screen.copy(destination = { actions, arguments ->
        HomeRoute(if (learningLanguage == "en") HomeRoutes.HomeIelts else HomeRoutes.Home,
            arguments.courseId, authenticated, userName, viewModel, actions, onChooseCourse)
    })
}
