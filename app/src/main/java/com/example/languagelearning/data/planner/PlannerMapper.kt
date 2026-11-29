package com.example.languagelearning.data.planner

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*

fun GenerateTasksCommand.toRequest() = GenerateTasksRequest(from, to, expectedVersion)

fun SuggestedPlanTaskDto.toDomain() = SuggestedPlanTask(
    kind.requireField("SuggestedPlanTask.kind"),
    title.requireField("SuggestedPlanTask.title"),
    estimatedMinutes.requireField("SuggestedPlanTask.estimatedMinutes"),
    startsAt.requireField("SuggestedPlanTask.startsAt").requireInstant("SuggestedPlanTask.startsAt"),
)

fun PlanTaskDto.toDomain() = PlanTask(
    id = id.requireField("PlanTask.id"),
    planId = planId.requireField("PlanTask.planId"),
    title = title.requireField("PlanTask.title"),
    startsAt = startsAt.requireField("PlanTask.startsAt").requireInstant("PlanTask.startsAt"),
    endsAt = endsAt.requireField("PlanTask.endsAt").requireInstant("PlanTask.endsAt"),
    status = status.requireField("PlanTask.status"),
    scheduleVersion = scheduleVersion.requireField("PlanTask.scheduleVersion"),
    kind = kind.requireField("PlanTask.kind"),
    lessonId = lessonId,
    estimatedMinutes = estimatedMinutes.requireField("PlanTask.estimatedMinutes"),
    assessmentId = assessmentId,
    pronunciationTaskId = pronunciationTaskId,
)

fun RescheduleTaskCommand.toRequest() = RescheduleTaskRequest(startsAt, endsAt, expectedVersion)

fun SaveGoalsCommand.toRequest() = SaveGoalsRequest(weeklyMinutes, targetDate, expectedVersion, assessmentCycle)

fun ScheduleWindowDto.toDomain() = ScheduleWindow(
    weekday.requireField("ScheduleWindow.weekday"),
    start.requireField("ScheduleWindow.start"),
    end.requireField("ScheduleWindow.end"),
)

fun StudyPlanDto.toDomain(): StudyPlan {
    val counts = progress.requireField("StudyPlan.progress")
    return StudyPlan(
        id = id.requireField("StudyPlan.id"),
        courseId = courseId.requireField("StudyPlan.courseId"),
        status = status.requireField("StudyPlan.status"),
        timezone = timezone.requireField("StudyPlan.timezone"),
        weeklyMinutes = weeklyMinutes.requireField("StudyPlan.weeklyMinutes"),
        availability = availability.requireField("StudyPlan.availability").mapRequired { it.toDomain() },
        targetDate = targetDate.requireField("StudyPlan.targetDate"),
        completedTasks = counts.completedTasks.requireField("PlanProgress.completedTasks"),
        totalTasks = counts.totalTasks.requireField("PlanProgress.totalTasks"),
        version = version.requireField("StudyPlan.version"),
        assessmentCycle = assessmentCycle,
    )
}

fun UpdateAvailabilityCommand.toRequest() = UpdateAvailabilityRequest(
    timezone, windows.map { ScheduleWindowDto(it.weekday, it.start, it.end) }, expectedVersion,
)
