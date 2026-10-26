package com.example.languagelearning.data.planner

/** Request shape from the backend contract. */
data class GenerateTasksRequest(
    val from: String,
    val to: String,
    val expectedVersion: Int,
)

/** Response shape from the backend contract. */
data class PlanTaskDto(
    val id: String? = null,
    val planId: String? = null,
    val title: String? = null,
    val startsAt: String? = null,
    val endsAt: String? = null,
    val status: String? = null,
    val scheduleVersion: Int? = null,
)

/** Request shape from the backend contract. */
data class RescheduleTaskRequest(
    val startsAt: String,
    val endsAt: String,
    val expectedVersion: Int,
)

/** Request shape from the backend contract. */
data class SaveGoalsRequest(
    val weeklyMinutes: Int,
    val targetDate: String? = null,
    val expectedVersion: Int? = null,
)

/** Response shape from the backend contract. */
data class ScheduleWindowDto(
    val weekday: Int? = null,
    val start: String? = null,
    val end: String? = null,
)

/** Response shape from the backend contract. */
data class StudyPlanDto(
    val id: String? = null,
    val courseId: String? = null,
    val status: String? = null,
    val timezone: String? = null,
    val weeklyMinutes: Int? = null,
    val availability: List<ScheduleWindowDto?>? = null,
    val version: Int? = null,
)

/** Request shape from the backend contract. */
data class UpdateAvailabilityRequest(
    val timezone: String,
    val windows: List<ScheduleWindowDto?>,
    val expectedVersion: Int,
)
