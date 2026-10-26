package com.example.languagelearning.feature.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.LessonRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LessonUiState(
    val courseId: String? = null, val unitId: String? = null, val lessons: List<Lesson> = emptyList(),
    val loading: Boolean = false, val loaded: Boolean = false, val error: String? = null,
    val lesson: Lesson? = null, val progress: LessonProgress? = null,
    val detailLoading: Boolean = false, val detailError: String? = null, val progressError: String? = null,
)

class LessonViewModel(private val repository: LessonRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(LessonUiState())
    val state = mutableState.asStateFlow()
    private var listJob: Job? = null
    private var detailJob: Job? = null
    private var requestedLessonId: String? = null
    private var userId: String? = null
    fun initialize(id: String?) {
        if (userId == id) return
        listJob?.cancel(); detailJob?.cancel()
        userId = id; requestedLessonId = null
        mutableState.value = LessonUiState()
    }
    fun list(courseId: String, unitId: String? = null, force: Boolean = false) {
        val current = state.value
        if (!force && current.courseId == courseId && current.unitId == unitId && (current.loading || current.loaded)) return
        listJob?.cancel()
        mutableState.value = current.copy(courseId = courseId, unitId = unitId, lessons = emptyList(), loading = true, loaded = false, error = null)
        listJob = viewModelScope.launch {
            try {
                val lessons = repository.listLessons(courseId, unitId)
                mutableState.value = state.value.copy(lessons = lessons, loaded = true)
            }
            catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(error = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(loading = false) }
        }
    }
    fun open(lessonId: String, force: Boolean = false) {
        if (!force && requestedLessonId == lessonId && (state.value.detailLoading || state.value.lesson != null)) return
        detailJob?.cancel(); requestedLessonId = lessonId
        mutableState.value = state.value.copy(lesson = null, progress = null, detailLoading = true, detailError = null, progressError = null)
        detailJob = viewModelScope.launch {
            try {
                val lesson = repository.getLesson(lessonId)
                mutableState.value = state.value.copy(lesson = lesson)
                try {
                    val progress = repository.getLessonProgress(lessonId)
                    mutableState.value = state.value.copy(progress = progress)
                }
                catch (error: Exception) {
                    if (error is CancellationException) throw error
                    mutableState.value = state.value.copy(progressError = errorMessage(error))
                }
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(detailError = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(detailLoading = false) }
        }
    }
}
