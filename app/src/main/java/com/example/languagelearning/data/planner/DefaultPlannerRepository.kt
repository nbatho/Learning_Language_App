package com.example.languagelearning.data.planner

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.PlannerRepository

class DefaultPlannerRepository(
    private val api: PlannerApi,
    private val session: SessionManager,
) : PlannerRepository {
    override suspend fun listTasks(courseId: String, from: String, to: String) = request {
        api.listTasks(it, courseId, from, to).mapData { tasks -> tasks.mapRequired(PlanTaskDto::toDomain) }
    }

    override suspend fun getPlan(courseId: String) = request {
        api.getPlan(it, courseId).mapData(StudyPlanDto::toDomain)
    }

    override suspend fun saveGoals(courseId: String, command: SaveGoalsCommand) = request {
        api.saveGoals(it, courseId, command.toRequest()).mapData(StudyPlanDto::toDomain)
    }

    override suspend fun updateAvailability(courseId: String, command: UpdateAvailabilityCommand) = request {
        api.updateAvailability(it, courseId, command.toRequest()).mapData(StudyPlanDto::toDomain)
    }

    override suspend fun previewTasks(courseId: String, command: GenerateTasksCommand): List<SuggestedPlanTask>? =
        try {
            request { api.previewTasks(it, courseId, command.toRequest()).mapData { rows -> rows.mapRequired(SuggestedPlanTaskDto::toDomain) } }
        } catch (error: AppException) {
            if (error.status != 404) throw error
            null
        }

    override suspend fun generateTasks(courseId: String, command: GenerateTasksCommand) = request {
        api.generateTasks(it, courseId, command.toRequest()).mapData { tasks -> tasks.mapRequired(PlanTaskDto::toDomain) }
    }

    override suspend fun rescheduleTask(taskId: String, command: RescheduleTaskCommand) = request {
        api.rescheduleTask(it, taskId, command.toRequest()).mapData(PlanTaskDto::toDomain)
    }

    override suspend fun pausePlan(courseId: String) = request {
        api.pausePlan(it, courseId).mapData(StudyPlanDto::toDomain)
    }

    override suspend fun resumePlan(courseId: String) = request {
        api.resumePlan(it, courseId).mapData(StudyPlanDto::toDomain)
    }

    override suspend fun cancelPlan(courseId: String, planId: String, version: Int) = request {
        api.cancelPlan(it, courseId, PlanVersionRequest(planId, version)).mapData(StudyPlanDto::toDomain)
    }

    override suspend fun completePlan(courseId: String, planId: String, version: Int) = request {
        api.completePlan(it, courseId, PlanVersionRequest(planId, version)).mapData(StudyPlanDto::toDomain)
    }

    override suspend fun deletePlan(courseId: String, planId: String, version: Int) = request {
        api.deletePlan(it, courseId, PlanVersionRequest(planId, version)).requireConfirmation()
    }

    override suspend fun skipTask(taskId: String, version: Int) = request {
        api.skipTask(it, taskId, TaskVersionRequest(version)).mapData(PlanTaskDto::toDomain)
    }

    override suspend fun cancelTask(taskId: String, version: Int) = request {
        api.cancelTask(it, taskId, TaskVersionRequest(version)).mapData(PlanTaskDto::toDomain)
    }

    private suspend fun <T> request(block: suspend (String) -> T) = apiCall(
        403 to "Tính năng lập kế hoạch chưa mở cho khóa học này hoặc bạn chưa ghi danh.",
        409 to "Lịch bị trùng hoặc kế hoạch đã thay đổi. Hãy kiểm tra lịch đã tải lại.",
    ) { session.authorized(block) }
}
