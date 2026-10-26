package com.example.languagelearning.feature.practice.writing

enum class WritingLanguage { EN, ZH }
enum class WritingMode { ARRANGE, GAP }

/** Local UI demo only. Production grading belongs to the practice API. */
data class WritingSession(
    val index: Int = 0, val selected: List<Int> = emptyList(),
    val firstResults: List<Boolean> = emptyList(), val checked: Boolean = false,
    val correct: Boolean = false, val reviewQueue: List<Int> = emptyList(),
    val reviewing: Boolean = false, val finished: Boolean = false, val pinyin: Boolean = true,
) {
    val questionIndex: Int get() = if (reviewing) reviewQueue.getOrElse(index) { 0 } else index
    val firstScore: Int get() = firstResults.count { it }
    fun select(id: Int, mode: WritingMode): WritingSession = if (checked || finished) this else copy(
        selected = if (mode == WritingMode.GAP) listOf(id)
        else if (id in selected) selected - id else selected + id)
    fun canCheck(mode: WritingMode, optionCount: Int): Boolean = !checked && !finished &&
        selected.size == (if (mode == WritingMode.ARRANGE) optionCount else 1)
    fun check(answer: List<Int>, mode: WritingMode, optionCount: Int): WritingSession {
        if (!canCheck(mode, optionCount)) return this
        val result = selected == answer
        return copy(checked = true, correct = result,
            firstResults = if (reviewing) firstResults else firstResults + result)
    }
    fun next(total: Int): WritingSession {
        if (!checked || finished) return this
        val count = if (reviewing) reviewQueue.size else total
        return if (index + 1 >= count) copy(finished = true)
        else copy(index = index + 1, selected = emptyList(), checked = false, correct = false)
    }
    fun review(): WritingSession {
        val wrong = firstResults.indices.filter { !firstResults[it] }
        if (!finished || wrong.isEmpty()) return this
        return copy(index = 0, selected = emptyList(), checked = false, correct = false,
            reviewQueue = wrong, reviewing = true, finished = false)
    }
}
