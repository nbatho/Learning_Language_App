package com.example.languagelearning.data.planner

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun GenerateTasksCommand.toRequest(): GenerateTasksRequest = pendingIntegration("mapper:planner.GenerateTasksCommand")

fun PlanTaskDto.toDomain(): PlanTask = pendingIntegration("mapper:planner.PlanTask")

fun RescheduleTaskCommand.toRequest(): RescheduleTaskRequest = pendingIntegration("mapper:planner.RescheduleTaskCommand")

fun SaveGoalsCommand.toRequest(): SaveGoalsRequest = pendingIntegration("mapper:planner.SaveGoalsCommand")

fun ScheduleWindowDto.toDomain(): ScheduleWindow = pendingIntegration("mapper:planner.ScheduleWindow")

fun StudyPlanDto.toDomain(): StudyPlan = pendingIntegration("mapper:planner.StudyPlan")

fun UpdateAvailabilityCommand.toRequest(): UpdateAvailabilityRequest = pendingIntegration("mapper:planner.UpdateAvailabilityCommand")
