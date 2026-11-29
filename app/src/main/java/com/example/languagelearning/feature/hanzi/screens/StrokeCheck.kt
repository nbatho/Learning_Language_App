package com.example.languagelearning.feature.hanzi.screens

import androidx.compose.ui.geometry.Offset
import kotlin.math.sqrt

internal data class StrokeMatch(val referenceIndex: Int, val reversed: Boolean)

internal fun StrokeMatch?.isCorrectAt(index: Int) = this != null && referenceIndex == index && !reversed

/** Compares normalized pad coordinates. Null means the stroke could not be matched reliably. */
internal fun checkStrokes(written: List<List<Offset>>, reference: List<List<Offset>>): List<StrokeMatch?> {
    val models = reference.map(::sampleStroke)
    return written.mapIndexed { index, points ->
        val input = sampleStroke(points) ?: return@mapIndexed null
        val candidates = models.mapIndexedNotNull { modelIndex, model ->
            if (model == null || input.length !in (0.45f * model.length)..(1.85f * model.length)) {
                return@mapIndexedNotNull null
            }
            val forward = distance(input, model, reversed = false)
            val backward = distance(input, model, reversed = true)
            val error = minOf(forward, backward)
            if (error > PositionTolerance) return@mapIndexedNotNull null
            Candidate(StrokeMatch(modelIndex, backward + DirectionMargin < forward), error)
        }
        val closest = candidates.minByOrNull { it.error } ?: return@mapIndexed null
        // Keep the expected stroke when nearby shapes are too close to distinguish reliably.
        val expected = candidates.firstOrNull { it.match.referenceIndex == index }
        (expected?.takeIf { it.error <= closest.error + OrderMargin } ?: closest).match
    }
}

private data class Candidate(val match: StrokeMatch, val error: Float)
private data class SampledStroke(val samples: List<Offset>, val length: Float)

private const val SampleCount = 24
private const val PositionTolerance = 0.09f
private const val DirectionMargin = 0.012f
private const val OrderMargin = 0.015f

private fun sampleStroke(points: List<Offset>): SampledStroke? {
    val vertices = points.filterIndexed { index, point -> index == 0 || points[index - 1] != point }
    if (vertices.size < 2) return null
    val distances = FloatArray(vertices.size)
    for (index in 1 until vertices.size) {
        distances[index] = distances[index - 1] + (vertices[index] - vertices[index - 1]).getDistance()
    }
    val length = distances.last()
    if (length <= 0f) return null
    var end = 1
    // Equal distances along the path keep pauses and touch sample rate out of the comparison.
    val samples = List(SampleCount) { index ->
        val target = length * index / (SampleCount - 1)
        while (end < distances.lastIndex && distances[end] < target) end++
        val start = end - 1
        val fraction = (target - distances[start]) / (distances[end] - distances[start])
        vertices[start] + (vertices[end] - vertices[start]) * fraction
    }
    return SampledStroke(samples, length)
}

private fun distance(input: SampledStroke, model: SampledStroke, reversed: Boolean): Float {
    var squaredError = 0f
    for (index in input.samples.indices) {
        val modelIndex = if (reversed) model.samples.lastIndex - index else index
        squaredError += (input.samples[index] - model.samples[modelIndex]).getDistanceSquared()
    }
    return sqrt(squaredError / SampleCount)
}
