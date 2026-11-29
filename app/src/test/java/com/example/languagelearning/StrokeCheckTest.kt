package com.example.languagelearning

import androidx.compose.ui.geometry.Offset
import com.example.languagelearning.feature.hanzi.screens.StrokeMatch
import com.example.languagelearning.feature.hanzi.screens.checkStrokes
import org.junit.Assert.assertEquals
import org.junit.Test

class StrokeCheckTest {
    private val horizontal = listOf(Offset(0.15f, 0.30f), Offset(0.82f, 0.30f))
    private val hook = listOf(Offset(0.56f, 0.15f), Offset(0.56f, 0.80f), Offset(0.43f, 0.72f))

    @Test fun comparesTheWholePathWithoutDependingOnSampleRate() {
        val traced = listOf(Offset(0.18f, 0.32f), Offset(0.19f, 0.32f), Offset(0.19f, 0.32f), Offset(0.80f, 0.29f))
        assertEquals(listOf(StrokeMatch(0, false), StrokeMatch(1, true)),
            checkStrokes(listOf(traced, hook.asReversed()), listOf(horizontal, hook)))
    }

    @Test fun tapsAndUnrelatedPathsAreNotMistakenForReversedStrokes() {
        val offModel = listOf(Offset(0.16f, 0.98f), Offset(0.82f, 0.98f))
        val tap = listOf(horizontal.first())
        assertEquals(listOf(null, null), checkStrokes(listOf(offModel, tap), listOf(horizontal, hook)))
    }
}
