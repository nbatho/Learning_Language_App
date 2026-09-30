package com.example.languagelearning.feature.planner.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.planner.screens.*

val plannerScreens = listOf(
    ScreenEntry("PLAN-01", "Học theo nhịp của bạn", "planner", true) { PlannerHomeScreen(it) },
    ScreenEntry("PLAN-02", "Mục tiêu học tập", "planner", false) { LearningGoalScreen(it) },
    ScreenEntry("PLAN-03", "Khi nào bạn rảnh?", "planner", false) { AvailabilityScreen(it) },
    ScreenEntry("PLAN-04", "Lịch dành cho bạn", "planner", false) { SuggestedScheduleScreen(it) },
    ScreenEntry("PLAN-05", "Kế hoạch của bạn", "planner", true) { CurrentPlanScreen(it) },
    ScreenEntry("PLAN-06", "Lịch hiện tại chưa đủ", "planner", false) { InsufficientTimeScreen(it) },
    ScreenEntry("PLAN-07", "Dời buổi đã bỏ lỡ", "planner", false) { RescheduleScreen(it) },
    ScreenEntry("PLAN-08", "Tạm dừng kế hoạch?", "planner", false) { PausePlanScreen(it, state = PausePlanState.Confirmation) },
    ScreenEntry("PLAN-09", "Kế hoạch đã tạm dừng", "planner", true) { PausePlanScreen(it, state = PausePlanState.Paused) },
)
