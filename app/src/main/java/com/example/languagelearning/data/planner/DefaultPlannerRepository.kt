package com.example.languagelearning.data.planner

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PlannerRepository

/** Registered in AppContainer; methods throw API_NOT_INTEGRATED until the feature is integrated. */
class DefaultPlannerRepository(
    private val api: PlannerApi,
    private val session: SessionManager,
) : PlannerRepository {
    override suspend fun listTasks(courseId: String, from: String, to: String): List<PlanTask> =
        pendingIntegration("/api/v2/planner/tasks")

    override suspend fun getPlan(courseId: String): StudyPlan =
        pendingIntegration("/api/v2/planner/plans/:courseId")

    override suspend fun saveGoals(courseId: String, command: SaveGoalsCommand): StudyPlan =
        pendingIntegration("/api/v2/planner/plans/:courseId/goals")

    override suspend fun updateAvailability(courseId: String, command: UpdateAvailabilityCommand): StudyPlan =
        pendingIntegration("/api/v2/planner/plans/:courseId/availability")

    override suspend fun generateTasks(courseId: String, command: GenerateTasksCommand): List<PlanTask> =
        pendingIntegration("/api/v2/planner/plans/:courseId/tasks/generate")

    override suspend fun rescheduleTask(taskId: String, command: RescheduleTaskCommand): PlanTask =
        pendingIntegration("/api/v2/planner/tasks/:taskId/reschedule")

    override suspend fun pausePlan(courseId: String): StudyPlan =
        pendingIntegration("/api/v2/planner/plans/:courseId/pause")

    override suspend fun resumePlan(courseId: String): StudyPlan =
        pendingIntegration("/api/v2/planner/plans/:courseId/resume")
}
