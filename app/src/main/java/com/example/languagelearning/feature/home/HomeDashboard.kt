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

/** [pending]: the request is still running, so the screen draws a placeholder rather than nothing. */
internal data class DashboardSection<T>(val value: T? = null, val error: String? = null, val pending: Boolean = false)
internal data class TodaysTasks(val tasks: List<PlanTask>, val timezone: String)
internal data class HomeDashboard(
    val progress: DashboardSection<CourseProgress>,
    val review: DashboardSection<ReviewSchedule>,
    val schedule: DashboardSection<TodaysTasks>,
    val week: DashboardSection<PersonalStats>,
    val nextLesson: DashboardSection<Lesson>? = null,
    val today: DashboardSection<PersonalStats>? = null,
) {
    companion object {
        val Pending = HomeDashboard(DashboardSection(pending = true), DashboardSection(pending = true),
            DashboardSection(pending = true), DashboardSection(pending = true),
            DashboardSection(pending = true), DashboardSection(pending = true))
    }

    /** Loading stopped without an answer: a placeholder must never keep pulsing, so it turns into an error. */
    fun settled() = copy(progress = progress.settled(), review = review.settled(), schedule = schedule.settled(),
        week = week.settled(), nextLesson = nextLesson?.settled(), today = today?.settled())
}

private fun <T> DashboardSection<T>.settled() = if (pending) DashboardSection(error = "Chưa tải được dữ liệu này.") else this

internal class HomeDashboardLoader(
    private val progress: ProgressRepository,
    private val review: ReviewRepository,
    private val planner: PlannerRepository,
    private val clock: Clock = Clock.systemUTC(),
    private val lessons: LessonRepository? = null,
) {
    /**
     * Loads the sections concurrently. [onUpdate] receives the dashboard each time one section
     * finishes, so a slow request (the planner needs two) never holds back the others.
     */
    suspend fun load(course: Course?, user: User, reviewEnabled: Boolean, plannerEnabled: Boolean,
        onUpdate: (HomeDashboard) -> Unit = {}): HomeDashboard = coroutineScope {
        val zone = ZoneId.of(user.timezone)
        val today = LocalDate.now(clock.withZone(zone))
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val lock = Any()
        var shown = HomeDashboard.Pending
        fun publish(change: (HomeDashboard) -> HomeDashboard) = synchronized(lock) { shown = change(shown); onUpdate(shown) }
        val completion = async { section { course?.let { progress.getCourseProgress(it.id) } }.also { s -> publish { it.copy(progress = s) } } }
        // Same language-wide scope as the Review tab, so the due count matches the cards it shows.
        val due = async { section { if (reviewEnabled) review.getReviewSchedule(learningLanguageCode(user.preferredLanguage), null) else null }
            .also { s -> publish { it.copy(review = s) } } }
        val schedule = async { section { if (course != null && plannerEnabled) todayForPlan(course.id) else null }
            .also { s -> publish { it.copy(schedule = s) } } }
        val week = async { section { progress.stats(false, monday.toString(), zone.id) }.also { s -> publish { it.copy(week = s) } } }
        val next = async { section { course?.let { nextLesson(it.id) } }.also { s -> publish { it.copy(nextLesson = s) } } }
        val todayStats = async {
            // The weekly endpoint accepts any start date. Its range starts today, so only today's activity is present.
            section { progress.stats(false, today.toString(), zone.id) }.also { s -> publish { it.copy(today = s) } }
        }
        HomeDashboard(completion.await(), due.await(), schedule.await(), week.await(), next.await(), todayStats.await())
    }

    private suspend fun nextLesson(courseId: String): Lesson? {
        val repository = lessons ?: return null
        for (lesson in repository.listLessons(courseId)) {
            if (repository.getLessonProgress(lesson.id).status != "completed") return lesson
        }
        return null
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
