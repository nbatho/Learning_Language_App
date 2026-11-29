package com.example.languagelearning.feature.planner.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.domain.repository.PlannerRepository
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.planner.PlannerRoute


object PlannerRoutes {
    const val PlannerHome = "PLAN-01"
    const val LearningGoal = "PLAN-02"
    const val Availability = "PLAN-03"
    const val SuggestedSchedule = "PLAN-04"
    const val CurrentPlan = "PLAN-05"
    const val InsufficientTime = "PLAN-06"
    const val Reschedule = "PLAN-07"
    const val PausePlanConfirmation = "PLAN-08"
    const val PausePlanPaused = "PLAN-09"

    fun task(courseId: String?, taskId: String, scheduledAt: String): String =
        "$CurrentPlan?taskId=${android.net.Uri.encode(taskId)}&scheduledAt=${android.net.Uri.encode(scheduledAt)}" +
            (courseId?.let { "&courseId=${android.net.Uri.encode(it)}" } ?: "")
}

val plannerScreens = listOf(
    ScreenDefinition(route = PlannerRoutes.PlannerHome, feature = "planner", showBottomBar = true),
    ScreenDefinition(route = PlannerRoutes.LearningGoal, feature = "planner", showBottomBar = false),
    ScreenDefinition(route = PlannerRoutes.Availability, feature = "planner", showBottomBar = false),
    ScreenDefinition(route = PlannerRoutes.SuggestedSchedule, feature = "planner", showBottomBar = false),
    ScreenDefinition(route = PlannerRoutes.CurrentPlan, feature = "planner", showBottomBar = true),
    ScreenDefinition(route = PlannerRoutes.InsufficientTime, feature = "planner", showBottomBar = false),
    ScreenDefinition(route = PlannerRoutes.Reschedule, feature = "planner", showBottomBar = false),
    ScreenDefinition(route = PlannerRoutes.PausePlanConfirmation, feature = "planner", showBottomBar = false),
    ScreenDefinition(route = PlannerRoutes.PausePlanPaused, feature = "planner", showBottomBar = true),
)

fun plannerDestinations(repository: PlannerRepository, course: CourseViewModel, user: User?, language: String) = plannerScreens.map { screen ->
    screen.copy(destination = { actions, args ->
        val state by course.state.collectAsStateWithLifecycle()
        val selected = state.enrollments.firstOrNull { it.id == args.courseId } ?: state.homeCourse(language, null)
        PlannerRoute(actions, repository, user, selected, args.taskId, args.scheduledAt)
    })
}
