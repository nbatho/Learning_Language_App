package com.example.languagelearning.core.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve

/**
 * Placeholder card with the shape of the content still loading. It keeps the layout in place, so
 * the screen is usable at once and nothing jumps when the data arrives, unlike a blocking spinner.
 */
@Composable
fun StudySkeleton(modifier: Modifier = Modifier, lines: Int = 2, description: String = "Đang tải") {
    StudyPanel(modifier.semantics { contentDescription = description }, color = StudyColor.Surface, border = StudyColor.Border) {
        StudySkeletonLines(lines)
    }
}

/** The pulsing bars alone, for a placeholder inside a card that is already on screen. */
@Composable
fun StudySkeletonLines(lines: Int = 1) {
    val pulse by rememberInfiniteTransition(label = "skeleton").animateFloat(0.45f, 1f,
        infiniteRepeatable(tween(durationMillis = 800), RepeatMode.Reverse), label = "skeletonAlpha")
    repeat(lines.coerceAtLeast(1)) { line ->
        Box(Modifier.fillMaxWidth(if (line == 0) 0.55f else 0.85f).height(if (line == 0) 18.dp else 14.dp)
            .graphicsLayer { alpha = pulse }.clip(RoundedCornerShape(6.dp)).background(StudyColor.Track.resolve()))
    }
}
