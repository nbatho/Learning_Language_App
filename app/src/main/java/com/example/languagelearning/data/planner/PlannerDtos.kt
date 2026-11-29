package com.example.languagelearning.data.planner


data class GenerateTasksRequest(
    val from: String,
    val to: String,
    val expectedVersion: Int,
)


data class SuggestedPlanTaskDto(
    val kind: String? = null,
    val title: String? = null,
    val estimatedMinutes: Int? = null,
    val startsAt: String? = null,
)

data class PlanProgressDto(
    val totalTasks: Int? = null,
    val completedTasks: Int? = null,
    val scheduledTasks: Int? = null,
    val missedTasks: Int? = null,
    val skippedTasks: Int? = null,
    val percent: Double? = null,
)


/** kind: lesson | review | assessment | pronunciation; lessonId is null for non-lesson tasks. */
data class PlanTaskDto(
    val id: String? = null,
    val planId: String? = null,
    val kind: String? = null,
    val lessonId: String? = null,
    /** What an assessment or pronunciation task opens; null for other kinds. */
    val assessmentId: String? = null,
    val pronunciationTaskId: String? = null,
    val estimatedMinutes: Int? = null,
    val title: String? = null,
    val startsAt: String? = null,
    val endsAt: String? = null,
    val status: String? = null,
    val scheduleVersion: Int? = null,
)


/** Body of cancel, complete and delete plan: identifies the plan and its expected version. */
data class PlanVersionRequest(
    val planId: String,
    val expectedVersion: Int,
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
    val assessmentCycle: String? = null,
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
    val targetDate: String? = null,
    val progress: PlanProgressDto? = null,
    val assessmentCycle: String? = null,
    val availability: List<ScheduleWindowDto?>? = null,
    val version: Int? = null,
)


/** Body of skip and cancel task: the task's scheduleVersion. */
data class TaskVersionRequest(
    val expectedVersion: Int,
)


data class UpdateAvailabilityRequest(
    val timezone: String,
    val windows: List<ScheduleWindowDto?>,
    val expectedVersion: Int,
)
