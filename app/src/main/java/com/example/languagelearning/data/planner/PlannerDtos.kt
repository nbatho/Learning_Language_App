package com.example.languagelearning.data.planner


data class GenerateTasksRequest(
    val from: String,
    val to: String,
    val expectedVersion: Int,
)


data class PlanTaskDto(
    val id: String? = null,
    val planId: String? = null,
    val title: String? = null,
    val startsAt: String? = null,
    val endsAt: String? = null,
    val status: String? = null,
    val scheduleVersion: Int? = null,
)


data class RescheduleTaskRequest(
    val startsAt: String,
    val endsAt: String,
    val expectedVersion: Int,
)


data class SaveGoalsRequest(
    val weeklyMinutes: Int,
    val targetDate: String? = null,
    val expectedVersion: Int? = null,
)


data class ScheduleWindowDto(
    val weekday: Int? = null,
    val start: String? = null,
    val end: String? = null,
)


data class StudyPlanDto(
    val id: String? = null,
    val courseId: String? = null,
    val status: String? = null,
    val timezone: String? = null,
    val weeklyMinutes: Int? = null,
    val availability: List<ScheduleWindowDto?>? = null,
    val version: Int? = null,
)


data class UpdateAvailabilityRequest(
    val timezone: String,
    val windows: List<ScheduleWindowDto?>,
    val expectedVersion: Int,
)
