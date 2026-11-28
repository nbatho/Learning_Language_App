package com.example.languagelearning.feature.course

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.cache.SnapshotCache
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.CourseRepository
import com.example.languagelearning.domain.repository.ProgressRepository
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CourseUiState(
    val loading: Boolean = false, val loaded: Boolean = false, val error: String? = null,
    val languages: List<LearningLanguage> = emptyList(), val courses: List<Course> = emptyList(),
    val enrollments: List<Course> = emptyList(), val selected: Course? = null,
    val units: List<CourseUnit> = emptyList(), val detailLoading: Boolean = false,
    val detailLoaded: Boolean = false, val detailError: String? = null,
    val enrolling: Boolean = false, val destination: String? = null,
    val learningLanguage: String = "zh",
    val progress: CourseProgress? = null,
    val progressError: String? = null,
    /** The catalog on screen came from the device snapshot and the backend has not confirmed it yet. */
    val stale: Boolean = false,
    /** Refreshing a catalog already on screen failed; it stays usable and this is only reported. */
    val refreshError: String? = null,
) {
    fun visibleCourses(enrolledOnly: Boolean): List<Course> =
        (if (enrolledOnly) enrollments else courses).filter { it.languageCode == learningLanguage }

    fun homeCourse(languageCode: String, courseId: String?): Course? =
        enrollments.filter { it.languageCode == languageCode }.let { matching ->
            matching.firstOrNull { it.id == courseId } ?: matching.firstOrNull()
        }
}

/** What a catalog snapshot keeps: everything [CourseViewModel.load] fetches. */
internal data class CourseCatalogSnapshot(val languages: List<LearningLanguage>, val courses: List<Course>, val enrollments: List<Course>)

/** A course and its units, as [CourseViewModel.select] shows them. */
internal data class CourseDetailSnapshot(val course: Course, val units: List<CourseUnit>)

class CourseViewModel(private val repository: CourseRepository,
    private val progressRepository: ProgressRepository? = null,
    private val snapshots: SnapshotCache? = null,
    private val io: CoroutineDispatcher = Dispatchers.IO) : ViewModel() {
    private val mutableState = MutableStateFlow(CourseUiState())
    val state = mutableState.asStateFlow()
    private var catalogJob: Job? = null
    private var detailJob: Job? = null
    private var enrollmentJob: Job? = null
    private var progressJob: Job? = null
    private var requestedCourseId: String? = null
    private var userId: String? = null
    /** Course details opened in this session, most recent last. */
    private val details = LinkedHashMap<String, CourseDetailSnapshot>()

    fun initialize(id: String?) {
        if (userId == id) return
        catalogJob?.cancel(); detailJob?.cancel(); enrollmentJob?.cancel(); progressJob?.cancel()
        userId = id
        requestedCourseId = null
        details.clear()
        mutableState.value = CourseUiState()
    }
    fun useLanguage(preferredLanguage: String?) {
        val language = learningLanguageCode(preferredLanguage)
        if (state.value.learningLanguage == language) return
        detailJob?.cancel(); enrollmentJob?.cancel(); progressJob?.cancel()
        requestedCourseId = null
        mutableState.value = state.value.copy(learningLanguage = language, selected = null, units = emptyList(),
            detailLoading = false, detailLoaded = false, detailError = null, enrolling = false, destination = null,
            progress = null, progressError = null)
    }
    fun load(force: Boolean = false) {
        if (state.value.loading || (state.value.loaded && !force)) return
        mutableState.value = state.value.copy(loading = true, error = null, refreshError = null)
        val account = userId
        catalogJob = viewModelScope.launch {
            try {
                // The last catalog of this account shows at once; the requests below replace it.
                if (!state.value.loaded && account != null) snapshots
                    ?.let { cache -> withContext(io) { cache.read(account, CATALOG_SNAPSHOT, CourseCatalogSnapshot::class.java) } }
                    ?.let { saved ->
                        if (!state.value.loaded) mutableState.value = state.value.copy(languages = saved.languages,
                            courses = saved.courses, enrollments = saved.enrollments, loaded = true, stale = true)
                    }
                coroutineScope {
                    val languages = async { repository.listLanguages() }
                    val courses = async { repository.listCourses() }
                    val enrollments = async { repository.listEnrollments() }
                    val languageData = languages.await()
                    val courseData = courses.await()
                    val enrollmentData = enrollments.await()
                    mutableState.value = state.value.copy(languages = languageData, courses = courseData,
                        enrollments = enrollmentData, loaded = true, stale = false)
                    if (account != null) snapshots?.let { cache ->
                        withContext(io) { cache.write(account, CATALOG_SNAPSHOT, CourseCatalogSnapshot(languageData, courseData, enrollmentData)) }
                    }
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                // A catalog on screen (saved or loaded earlier) stays usable; only one never loaded blocks the screens.
                mutableState.value = if (state.value.loaded) state.value.copy(refreshError = errorMessage(error))
                    else state.value.copy(error = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(loading = false) }
        }
    }
    fun select(courseId: String, force: Boolean = false) {
        if (!force && requestedCourseId == courseId && (state.value.detailLoaded || state.value.detailLoading)) return
        detailJob?.cancel()
        progressJob?.cancel()
        requestedCourseId = courseId
        val account = userId
        // The course already on screen, or the last one opened in this session, stays visible while it refreshes.
        val known = state.value.takeIf { it.selected?.id == courseId }?.let { CourseDetailSnapshot(it.selected!!, it.units) }
            ?: details[courseId]
        mutableState.value = state.value.copy(selected = known?.course, units = known?.units.orEmpty(), detailLoading = true,
            detailLoaded = false, detailError = null,
            progress = state.value.progress?.takeIf { it.courseId == courseId }, progressError = null)
        detailJob = viewModelScope.launch {
            try {
                if (known == null && account != null) snapshots
                    ?.let { cache -> withContext(io) { cache.read(account, detailSnapshot(courseId), CourseDetailSnapshot::class.java) } }
                    ?.takeIf { it.course.id == courseId && state.value.selected == null }
                    ?.let { saved -> mutableState.value = state.value.copy(selected = saved.course, units = saved.units) }
                // Independent requests: fetch both at once instead of one after the other.
                val (course, units) = coroutineScope {
                    val course = async { repository.getCourse(courseId) }
                    val units = async { repository.listUnits(courseId) }
                    course.await() to units.await()
                }
                mutableState.value = state.value.copy(selected = course, units = units, detailLoaded = true)
                remember(account, CourseDetailSnapshot(course, units))
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                // A course no longer published or allowed must not stay on screen from a saved copy.
                val gone = (error as? AppException)?.status in setOf(403, 404)
                if (gone) details.remove(courseId)
                mutableState.value = if (gone) state.value.copy(selected = null, units = emptyList(), detailError = errorMessage(error))
                    else state.value.copy(detailError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(detailLoading = false) }
        }
    }

    private suspend fun remember(account: String?, detail: CourseDetailSnapshot) {
        details[detail.course.id] = detail
        while (details.size > DETAIL_CACHE_SIZE) details.remove(details.keys.first())
        if (account != null) snapshots?.let { cache -> withContext(io) { cache.write(account, detailSnapshot(detail.course.id), detail) } }
    }

    fun loadProgress(courseId: String) {
        val repository = progressRepository ?: return
        if (state.value.enrollments.none { it.id == courseId } || requestedCourseId != courseId) return
        progressJob?.cancel()
        mutableState.value = state.value.copy(progressError = null)
        progressJob = viewModelScope.launch {
            try {
                val progress = repository.getCourseProgress(courseId)
                ensureActive()
                mutableState.value = state.value.copy(progress = progress)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                ensureActive()
                mutableState.value = state.value.copy(progressError = errorMessage(error))
            }
        }
    }

    internal suspend fun progressFor(courseId: String): CourseProgress? =
        progressRepository?.getCourseProgress(courseId)

    fun enroll() {
        val course = state.value.selected ?: return
        if (state.value.enrolling || !state.value.loaded || state.value.error != null ||
            state.value.enrollments.any { it.id == course.id }) return
        mutableState.value = state.value.copy(enrolling = true, detailError = null)
        enrollmentJob = viewModelScope.launch {
            try {
                val enrollment = repository.enrollCourse(course.id)
                if (enrollment.courseId != course.id || enrollment.status != "enrolled") {
                    throw AppException("INVALID_RESPONSE", "Máy chủ chưa xác nhận ghi danh khóa học này. Hãy tải lại.")
                }
                mutableState.value = state.value.copy(enrollments = state.value.enrollments.filterNot { it.id == course.id } + course,
                    destination = if (state.value.selected?.id == course.id)
                        "${if (course.languageCode == "en") CourseRoutes.IeltsRoadmap else LessonRoutes.LessonRoadmap}?courseId=${course.id}" else null)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(detailError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(enrolling = false) }
        }
    }
    fun navigated() { mutableState.value = state.value.copy(destination = null) }

    private companion object {
        const val CATALOG_SNAPSHOT = "course.catalog"
        const val DETAIL_CACHE_SIZE = 10
        fun detailSnapshot(courseId: String) = "course.detail.${courseId.filter { it.isLetterOrDigit() || it == '-' || it == '_' }}"
    }
}
