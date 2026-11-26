package com.example.languagelearning.feature.course

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
) {
    fun visibleCourses(enrolledOnly: Boolean): List<Course> =
        (if (enrolledOnly) enrollments else courses).filter { it.languageCode == learningLanguage }

    fun homeCourse(languageCode: String, courseId: String?): Course? =
        enrollments.filter { it.languageCode == languageCode }.let { matching ->
            matching.firstOrNull { it.id == courseId } ?: matching.firstOrNull()
        }
}

class CourseViewModel(private val repository: CourseRepository,
    private val progressRepository: ProgressRepository? = null) : ViewModel() {
    private val mutableState = MutableStateFlow(CourseUiState())
    val state = mutableState.asStateFlow()
    private var catalogJob: Job? = null
    private var detailJob: Job? = null
    private var enrollmentJob: Job? = null
    private var progressJob: Job? = null
    private var requestedCourseId: String? = null
    private var userId: String? = null

    fun initialize(id: String?) {
        if (userId == id) return
        catalogJob?.cancel(); detailJob?.cancel(); enrollmentJob?.cancel(); progressJob?.cancel()
        userId = id
        requestedCourseId = null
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
        mutableState.value = state.value.copy(loading = true, error = null)
        catalogJob = viewModelScope.launch {
            try {
                coroutineScope {
                    val languages = async { repository.listLanguages() }
                    val courses = async { repository.listCourses() }
                    val enrollments = async { repository.listEnrollments() }
                    val languageData = languages.await()
                    val courseData = courses.await()
                    val enrollmentData = enrollments.await()
                    mutableState.value = state.value.copy(languages = languageData, courses = courseData,
                        enrollments = enrollmentData, loaded = true)
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(error = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(loading = false) }
        }
    }
    fun select(courseId: String, force: Boolean = false) {
        if (!force && requestedCourseId == courseId && (state.value.detailLoaded || state.value.detailLoading)) return
        detailJob?.cancel()
        progressJob?.cancel()
        requestedCourseId = courseId
        mutableState.value = state.value.copy(selected = null, units = emptyList(), detailLoading = true, detailLoaded = false, detailError = null, progress = null, progressError = null)
        detailJob = viewModelScope.launch {
            try {
                val course = repository.getCourse(courseId)
                val units = repository.listUnits(courseId)
                mutableState.value = state.value.copy(selected = course, units = units, detailLoaded = true)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(detailError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(detailLoading = false) }
        }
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

    fun enroll() {
        val course = state.value.selected ?: return
        if (state.value.enrolling || !state.value.loaded || state.value.loading || state.value.error != null ||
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
}
