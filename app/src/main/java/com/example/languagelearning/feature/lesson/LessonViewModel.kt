package com.example.languagelearning.feature.lesson

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.languagelearning.core.cache.SnapshotCache
import com.example.languagelearning.core.ui.error.errorMessage
import com.example.languagelearning.domain.error.AppException
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.LessonRepository
import com.example.languagelearning.domain.repository.VocabularyRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LessonUiState(
    val courseId: String? = null, val unitId: String? = null, val lessons: List<Lesson> = emptyList(),
    val loading: Boolean = false, val loaded: Boolean = false, val error: String? = null,
    val lesson: Lesson? = null, val progress: LessonProgress? = null,
    val detailLoading: Boolean = false, val detailError: String? = null, val progressError: String? = null,
    val progressLoading: Boolean = false,
    /** Words of the open lesson; null while unknown or when vocabulary is off for the course. */
    val lexemes: List<Lexeme>? = null, val lexemesLoading: Boolean = false, val lexemesError: String? = null,
)

/** A lesson list as the device keeps it between launches (summaries only, no lesson content). */
internal data class LessonListSnapshot(val courseId: String, val unitId: String?, val lessons: List<Lesson>)

class LessonViewModel(private val repository: LessonRepository,
    private val vocabulary: VocabularyRepository? = null,
    private val snapshots: SnapshotCache? = null,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val nowMillis: () -> Long = { System.nanoTime() / 1_000_000 }) : ViewModel() {
    private data class CachedLesson(val lesson: Lesson, val loadedAt: Long, val progress: LessonProgress? = null)
    private data class ListKey(val courseId: String, val unitId: String?)
    private data class CachedList(val lessons: List<Lesson>, val loadedAt: Long)
    private val contentCache = LinkedHashMap<String, CachedLesson>(16, 0.75f, true)
    private val listCache = LinkedHashMap<ListKey, CachedList>(16, 0.75f, true)
    private val mutableState = MutableStateFlow(LessonUiState())
    val state = mutableState.asStateFlow()
    private var listJob: Job? = null
    private var detailJob: Job? = null
    private var lexemeJob: Job? = null
    private val lexemeCache = LinkedHashMap<String, List<Lexeme>>(16, 0.75f, true)
    private var requestedLessonId: String? = null
    private var userId: String? = null
    fun initialize(id: String?) {
        if (userId == id) return
        listJob?.cancel(); detailJob?.cancel(); lexemeJob?.cancel()
        userId = id; requestedLessonId = null
        contentCache.clear(); listCache.clear(); lexemeCache.clear()
        mutableState.value = LessonUiState()
    }
    fun list(courseId: String, unitId: String? = null, force: Boolean = false) {
        val current = state.value
        if (!force && current.courseId == courseId && current.unitId == unitId && current.loading) return
        listJob?.cancel()
        val key = ListKey(courseId, unitId)
        val cached = listCache[key]
        val fresh = cached != null && nowMillis() - cached.loadedAt < CACHE_TTL_MILLIS
        mutableState.value = current.copy(courseId = courseId, unitId = unitId, lessons = cached?.lessons.orEmpty(),
            loading = force || !fresh, loaded = cached != null, error = null)
        if (!force && fresh) return
        val account = userId
        listJob = viewModelScope.launch {
            try {
                // Cold start: the list saved on the device shows while the backend is asked.
                if (cached == null && account != null) snapshots
                    ?.let { cache -> withContext(io) { cache.read(account, listSnapshot(key), LessonListSnapshot::class.java) } }
                    ?.takeIf { it.courseId == courseId && it.unitId == unitId && state.value.lessons.isEmpty() }
                    ?.let { saved -> mutableState.value = state.value.copy(lessons = saved.lessons, loaded = true) }
                val lessons = repository.listLessons(courseId, unitId)
                // A newer revision in the catalog invalidates its cached content.
                lessons.forEach { summary ->
                    contentCache[summary.id]?.takeIf { it.lesson.contentVersion != summary.contentVersion }?.let {
                        contentCache.remove(summary.id)
                    }
                }
                listCache[key] = CachedList(lessons, nowMillis())
                trimCache(listCache, 10)
                mutableState.value = state.value.copy(lessons = lessons, loaded = true)
                if (account != null) snapshots?.let { cache ->
                    withContext(io) { cache.write(account, listSnapshot(key), LessonListSnapshot(courseId, unitId, lessons.map { it.copy(content = null) })) }
                }
            }
            catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(error = errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(loading = false) }
        }
    }
    fun open(lessonId: String, force: Boolean = false) {
        if (!force && requestedLessonId == lessonId && detailJob?.isActive == true) return
        detailJob?.cancel(); requestedLessonId = lessonId
        loadLexemes(lessonId, force)
        val cached = contentCache[lessonId]
        val fresh = cached != null && nowMillis() - cached.loadedAt < CACHE_TTL_MILLIS
        mutableState.value = state.value.copy(lesson = cached?.lesson, progress = cached?.progress,
            detailLoading = force || !fresh, detailError = null, progressError = null, progressLoading = true)
        detailJob = viewModelScope.launch {
            try {
                supervisorScope {
                    // Progress is independent of the content revision and must remain current after practice.
                    val progressRequest = async { repository.getLessonProgress(lessonId) }
                    try {
                        val lesson = if (!force && fresh) requireNotNull(cached).lesson else repository.getLesson(lessonId)
                        if (force || !fresh) {
                            contentCache[lessonId] = CachedLesson(lesson, nowMillis(), cached?.progress)
                            trimCache(contentCache, 20)
                        }
                        mutableState.value = state.value.copy(lesson = lesson, detailLoading = false)
                    } catch (error: Exception) {
                        progressRequest.cancel()
                        if (error is CancellationException) throw error
                        evictIfDenied(lessonId, error)
                        mutableState.value = state.value.copy(detailError = errorMessage(error))
                        return@supervisorScope
                    }
                    try {
                        val progress = progressRequest.await()
                        contentCache[lessonId]?.let { contentCache[lessonId] = it.copy(progress = progress) }
                        mutableState.value = state.value.copy(progress = progress)
                    } catch (error: Exception) {
                        if (error is CancellationException) throw error
                        if (evictIfDenied(lessonId, error)) {
                            mutableState.value = state.value.copy(detailError = errorMessage(error))
                        } else mutableState.value = state.value.copy(progressError = errorMessage(error))
                    }
                }
            } finally { if (isActive) mutableState.value = state.value.copy(detailLoading = false, progressLoading = false) }
        }
    }

    internal suspend fun roadmapProgress(lessons: List<Lesson>, onProgress: (Map<String, LessonProgress>) -> Unit) {
        val progress = mutableMapOf<String, LessonProgress>()
        for (batch in lessons.chunked(4)) {
            val results = coroutineScope {
                batch.map { lesson ->
                    async {
                        try { repository.getLessonProgress(lesson.id) }
                        catch (cancelled: CancellationException) { throw cancelled }
                        catch (_: Exception) { null }
                    }
                }.awaitAll()
            }
            progress.putAll(results.filterNotNull().associateBy { it.lessonId })
            onProgress(progress.toMap())
        }
    }

    /** GET /vocabulary/lessons/:lessonId; 403 (vocabulary off or not enrolled) hides the section. */
    private fun loadLexemes(lessonId: String, force: Boolean) {
        val repository = vocabulary ?: return
        lexemeJob?.cancel()
        val cached = lexemeCache[lessonId]
        mutableState.value = state.value.copy(lexemes = cached, lexemesLoading = cached == null || force, lexemesError = null)
        if (cached != null && !force) { mutableState.value = state.value.copy(lexemesLoading = false); return }
        lexemeJob = viewModelScope.launch {
            try {
                val lexemes = repository.listLessonLexemes(lessonId)
                lexemeCache[lessonId] = lexemes
                trimCache(lexemeCache, 20)
                mutableState.value = state.value.copy(lexemes = lexemes)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                mutableState.value = state.value.copy(lexemes = null,
                    lexemesError = if ((error as? AppException)?.status == 403) null else errorMessage(error))
            } finally { if (isActive) mutableState.value = state.value.copy(lexemesLoading = false) }
        }
    }

    private fun evictIfDenied(lessonId: String, error: Exception): Boolean {
        if ((error as? AppException)?.status !in setOf(401, 403, 404)) return false
        contentCache.remove(lessonId)
        mutableState.value = state.value.copy(lesson = null, progress = null)
        return true
    }

    private fun <K, V> trimCache(cache: LinkedHashMap<K, V>, limit: Int) {
        while (cache.size > limit) cache.remove(cache.keys.first())
    }

    private fun listSnapshot(key: ListKey) =
        "lesson.list." + listOfNotNull(key.courseId, key.unitId).joinToString(".") { id -> id.filter { it.isLetterOrDigit() || it == '-' || it == '_' } }

    private companion object {
        const val CACHE_TTL_MILLIS = 5 * 60 * 1_000L
    }
}
