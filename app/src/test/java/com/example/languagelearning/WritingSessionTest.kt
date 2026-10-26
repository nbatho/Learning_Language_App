package com.example.languagelearning

import com.example.languagelearning.feature.practice.writing.*
import org.junit.Assert.*
import org.junit.Test

class WritingSessionTest {
    @Test fun incompleteOrderCannotBeCheckedAndTokensCanBeRemoved() {
        val state = WritingSession().select(1, WritingMode.ARRANGE).select(0, WritingMode.ARRANGE)
        assertFalse(state.canCheck(WritingMode.ARRANGE, 3))
        assertEquals(state, state.check(listOf(1, 0, 2), WritingMode.ARRANGE, 3))
        assertEquals(listOf(0), state.select(1, WritingMode.ARRANGE).selected)
    }
    @Test fun choosingAnotherOptionReplacesTheOldOne() {
        val state = WritingSession().select(0, WritingMode.GAP).select(2, WritingMode.GAP)
        assertEquals(listOf(2), state.selected)
        assertTrue(state.check(listOf(2), WritingMode.GAP, 3).correct)
    }
    @Test fun completionRequiresEveryAnswerAndReviewPreservesFirstScore() {
        var state = WritingSession()
        repeat(3) { index ->
            assertFalse(state.finished)
            state = state.select(if (index == 1) 0 else 1, WritingMode.GAP)
                .check(listOf(1), WritingMode.GAP, 3)
            assertEquals(state, state.check(listOf(1), WritingMode.GAP, 3))
            state = state.next(3)
        }
        assertTrue(state.finished)
        assertEquals(2, state.firstScore)
        state = state.review()
        assertEquals(1, state.questionIndex)
        state = state.select(1, WritingMode.GAP).check(listOf(1), WritingMode.GAP, 3).next(3)
        assertTrue(state.finished)
        assertEquals(listOf(true, false, true), state.firstResults)
        assertEquals(2, state.firstScore)
    }
    @Test fun repeatedWordsStillUseDistinctTokenIds() {
        val state = WritingSession().select(2, WritingMode.ARRANGE).select(0, WritingMode.ARRANGE)
            .select(1, WritingMode.ARRANGE).check(listOf(2, 0, 1), WritingMode.ARRANGE, 3)
        assertTrue(state.correct)
        assertEquals(state, state.select(0, WritingMode.ARRANGE))
    }
    @Test fun allFourSampleCombinationsHaveValidAnswers() {
        WritingLanguage.entries.forEach { language ->
            writingSamples(language).forEach { question ->
                assertEquals(question.tokens.indices.toSet(), question.order.toSet())
                assertTrue(question.answer in question.options.indices)
                if (language == WritingLanguage.ZH) {
                    assertEquals(question.tokens.size, question.tokenPinyin.size)
                    assertEquals(question.options.size, question.optionPinyin.size)
                }
            }
        }
    }
}
