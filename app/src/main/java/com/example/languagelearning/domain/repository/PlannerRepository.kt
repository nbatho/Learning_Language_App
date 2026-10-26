package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface PlannerRepository {
    suspend fun listTasks(courseId: String, from: String, to: String): List<PlanTask>
    suspend fun getPlan(courseId: String): StudyPlan
    suspend fun saveGoals(courseId: String, command: SaveGoalsCommand): StudyPlan
    suspend fun updateAvailability(courseId: String, command: UpdateAvailabilityCommand): StudyPlan
    suspend fun generateTasks(courseId: String, command: GenerateTasksCommand): List<PlanTask>
    suspend fun rescheduleTask(taskId: String, command: RescheduleTaskCommand): PlanTask
    suspend fun pausePlan(courseId: String): StudyPlan
    suspend fun resumePlan(courseId: String): StudyPlan
}
