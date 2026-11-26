package com.example.languagelearning.feature.home

import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.*
import java.time.*
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

internal data class DashboardSection<T>(val value: T? = null, val error: String? = null)
internal data class TodaysTasks(val tasks: List<PlanTask>, val timezone: String)
internal data class HomeDashboard(
    val progress: DashboardSection<CourseProgress>,
    val review: DashboardSection<ReviewSchedule>,
    val schedule: DashboardSection<TodaysTasks>,
    val week: DashboardSection<PersonalStats>,
)

internal class HomeDashboardLoader(
    private val progress: ProgressRepository,
    private val review: ReviewRepository,
    private val planner: PlannerRepository,
    private val clock: Clock = Clock.systemUTC(),
) {
    suspend fun load(course: Course?, user: User, reviewEnabled: Boolean, plannerEnabled: Boolean): HomeDashboard = coroutineScope {
        val zone = ZoneId.of(user.timezone)
        val today = LocalDate.now(clock.withZone(zone))
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val completion = async { section { course?.let { progress.getCourseProgress(it.id) } } }
        // Same language-wide scope as the Review tab, so the due count matches the cards it shows.
        val due = async { section { if (reviewEnabled) review.getReviewSchedule(learningLanguageCode(user.preferredLanguage), null) else null } }
        val schedule = async { section { if (course != null && plannerEnabled) todayForPlan(course.id) else null } }
        val week = async { section { progress.stats(false, monday.toString(), zone.id) } }
        HomeDashboard(completion.await(), due.await(), schedule.await(), week.await())
    }

    private suspend fun todayForPlan(courseId: String): TodaysTasks? {
        val plan = try { planner.getPlan(courseId) }
        catch (error: AppException) { if (error.status == 404) return TodaysTasks(emptyList(), "UTC") else throw error }
        val date = LocalDate.now(clock.withZone(ZoneId.of(plan.timezone))).toString()
        val tasks = planner.listTasks(courseId, date, date).filter { it.planId == plan.id && it.status == "scheduled" }
        return TodaysTasks(if (plan.status == "active") tasks else emptyList(), plan.timezone)
    }

    private suspend fun <T> section(load: suspend () -> T?): DashboardSection<T> = try {
        DashboardSection(value = load())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        DashboardSection(error = errorMessage(error))
    }
}
