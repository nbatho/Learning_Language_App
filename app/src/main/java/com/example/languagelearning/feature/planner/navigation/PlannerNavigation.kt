package com.example.languagelearning.feature.planner.navigation

import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.domain.repository.PlannerRepository
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.planner.PlannerRoute
import com.example.languagelearning.feature.planner.screens.*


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
    ScreenDefinition(route = PlannerRoutes.PlannerHome, title = "Học theo nhịp của bạn", feature = "planner", showBottomBar = true) { PlannerHomeScreen(it) },
    ScreenDefinition(route = PlannerRoutes.LearningGoal, title = "Mục tiêu học tập", feature = "planner", showBottomBar = false) { LearningGoalScreen(it) },
    ScreenDefinition(route = PlannerRoutes.Availability, title = "Khi nào bạn rảnh?", feature = "planner", showBottomBar = false) { AvailabilityScreen(it) },
    ScreenDefinition(route = PlannerRoutes.SuggestedSchedule, title = "Lịch dành cho bạn", feature = "planner", showBottomBar = false) { SuggestedScheduleScreen(it) },
    ScreenDefinition(route = PlannerRoutes.CurrentPlan, title = "Kế hoạch của bạn", feature = "planner", showBottomBar = true) { CurrentPlanScreen(it) },
    ScreenDefinition(route = PlannerRoutes.InsufficientTime, title = "Lịch hiện tại chưa đủ", feature = "planner", showBottomBar = false) { InsufficientTimeScreen(it) },
    ScreenDefinition(route = PlannerRoutes.Reschedule, title = "Dời buổi đã bỏ lỡ", feature = "planner", showBottomBar = false) { RescheduleScreen(it) },
    ScreenDefinition(route = PlannerRoutes.PausePlanConfirmation, title = "Tạm dừng kế hoạch?", feature = "planner", showBottomBar = false) { PausePlanScreen(it, state = PausePlanState.Confirmation) },
    ScreenDefinition(route = PlannerRoutes.PausePlanPaused, title = "Kế hoạch đã tạm dừng", feature = "planner", showBottomBar = true) { PausePlanScreen(it, state = PausePlanState.Paused) },
)

fun plannerDestinations(repository: PlannerRepository, course: CourseViewModel, user: User?, language: String) = plannerScreens.map { screen ->
    screen.copy(destination = { actions, args ->
        val state by course.state.collectAsStateWithLifecycle()
        val selected = state.enrollments.firstOrNull { it.id == args.courseId } ?: state.homeCourse(language, null)
        PlannerRoute(actions, repository, user, selected, args.taskId, args.scheduledAt)
    })
}
