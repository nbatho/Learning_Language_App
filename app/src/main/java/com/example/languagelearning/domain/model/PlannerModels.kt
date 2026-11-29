package com.example.languagelearning.domain.model

data class GenerateTasksCommand(
    val from: String,
    val to: String,
    val expectedVersion: Int,
)

data class SuggestedPlanTask(val kind: String, val title: String, val estimatedMinutes: Int, val startsAt: String)

data class PlanTask(
    val id: String,
    val planId: String,
    val title: String,
    val startsAt: String,
    val endsAt: String,
    val status: String,
    val scheduleVersion: Int,
    val kind: String,
    val lessonId: String?,
    val estimatedMinutes: Int,
    val assessmentId: String? = null,
    val pronunciationTaskId: String? = null,
) {
    /** An assessment task follows its assignment window: the backend refuses moving, skipping or cancelling it. */
    val fixed: Boolean get() = kind == "assessment"
}

data class RescheduleTaskCommand(
    val startsAt: String,
    val endsAt: String,
    val expectedVersion: Int,
)

data class SaveGoalsCommand(
    val weeklyMinutes: Int,
    val targetDate: String? = null,
    val expectedVersion: Int? = null,
    val assessmentCycle: String? = null,
)

data class ScheduleWindow(
    val weekday: Int,
    val start: String,
    val end: String,
)

data class StudyPlan(
    val id: String,
    val courseId: String,
    val status: String,
    val timezone: String,
    val weeklyMinutes: Int,
    val availability: List<ScheduleWindow>,
    val targetDate: String,
    val completedTasks: Int,
    val totalTasks: Int,
    val version: Int,
    val assessmentCycle: String? = null,
)

data class UpdateAvailabilityCommand(
    val timezone: String,
    val windows: List<ScheduleWindow>,
    val expectedVersion: Int,
)
