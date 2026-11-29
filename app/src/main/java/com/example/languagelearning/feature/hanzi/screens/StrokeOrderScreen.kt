package com.example.languagelearning.feature.hanzi.screens

import android.graphics.PathMeasure
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.StudyButton
import com.example.languagelearning.core.ui.components.StudyPanel
import com.example.languagelearning.core.ui.components.StudyScreen
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.V2Pill
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.feature.hanzi.navigation.HanziRoutes
import com.example.languagelearning.feature.hanzi.navigation.hanziRoute
import kotlin.math.ceil

@Composable
internal fun StrokeOrderScreen(symbol: String, title: String, actions: ScreenActions) {
    val strokes = rememberCharacterStrokes(symbol)
    if (strokes.isNullOrEmpty()) {
        CharacterStrokeStatus(symbol, title, stringResource(R.string.v2_hanzi_03_001), strokes == null, actions)
    } else {
        key(symbol) { StrokeOrderPlayer(symbol, title, strokes, actions) }
    }
}

@Composable
internal fun StrokeOrderPlayer(symbol: String, title: String, strokes: List<CharacterStroke>, actions: ScreenActions) {
    var progress by remember { mutableFloatStateOf(0f) }
    var playing by remember { mutableStateOf(true) }
    var slow by remember { mutableStateOf(false) }
    val duration = if (slow) 1440f else 720f
    val currentStroke by remember(strokes.size) {
        derivedStateOf { (ceil(progress).toInt() - 1).coerceIn(strokes.indices) }
    }
    val finished = !playing && progress >= strokes.size
    val count = stringResource(R.string.hanzi_stroke_progress, currentStroke + 1, strokes.size)
    LaunchedEffect(playing, duration) {
        if (!playing) return@LaunchedEffect
        var lastFrame = withFrameMillis { it }
        while (progress < strokes.size) {
            val frame = withFrameMillis { it }
            progress = (progress + (frame - lastFrame).coerceAtMost(50) / duration).coerceAtMost(strokes.size.toFloat())
            lastFrame = frame
        }
        playing = false
    }

    StudyScreen(gap = 12, topPadding = 12, footer = {
        StudyButton(stringResource(R.string.v2_hanzi_03_020), {
            actions.navigate(hanziRoute(HanziRoutes.Trace, symbol))
        })
    }) {
        V2TopBar(stringResource(R.string.v2_hanzi_03_001), title, actions.back) { V2Pill(count, "8f8fe.svg") }
        val boardLabel = stringResource(R.string.hanzi_stroke_diagram, symbol)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            StrokeBoard(strokes, currentStroke, { progress }, boardLabel)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StrokeControl(stringResource(R.string.v2_hanzi_03_005), Modifier.weight(1f)) {
                progress = 0f
                playing = true
            }
            StrokeControl(
                stringResource(if (playing) R.string.v2_hanzi_03_006 else R.string.hanzi_stroke_resume),
                Modifier.weight(1f),
                onClick = if (finished) null else ({ playing = !playing }),
            )
            val speed = stringResource(if (slow) R.string.v2_hanzi_03_007 else R.string.hanzi_stroke_normal_speed)
            val speedLabel = stringResource(R.string.hanzi_stroke_speed, speed)
            StrokeControl(speed, Modifier.weight(1f).semantics { contentDescription = speedLabel }) { slow = !slow }
        }
        strokes.chunked(3).forEachIndexed { row, items ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEachIndexed { column, stroke ->
                    val index = row * 3 + column
                    StrokeTile(stroke, index, currentStroke, Modifier.weight(1f)) {
                        playing = false
                        progress = (index + 1).toFloat()
                    }
                }
                repeat(3 - items.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun StrokeControl(label: String, modifier: Modifier, onClick: (() -> Unit)?) {
    val control = if (onClick == null) modifier.semantics { disabled() } else modifier
    StudyPanel(control, color = StudyColor.Surface, border = StudyColor.Border, radius = 24,
        horizontalPadding = 6, verticalPadding = 8, onClick = onClick, verticalAlignment = Alignment.CenterVertically) {
        StudyText(label, Modifier.fillMaxWidth(), size = 13, lineHeight = 18,
            weight = FontWeight.Bold, color = if (onClick == null) StudyColor.Muted else StudyColor.Heading,
            align = TextAlign.Center)
    }
}

@Composable
private fun StrokeTile(stroke: CharacterStroke, index: Int, active: Int, modifier: Modifier, onClick: () -> Unit) {
    val current = index == active
    val background = when {
        current -> StudyColor.BlueTint
        index < active -> StudyColor.Highlight
        else -> StudyColor.Surface
    }
    val edge = when {
        current -> StudyColor.Blue
        index < active -> StudyColor.Primary
        else -> StudyColor.Border
    }
    val ink = (if (current) StudyColor.BlueInk else StudyColor.Heading).resolve()
    StudyPanel(modifier.semantics { selected = current }, color = background, border = edge, radius = 12,
        gap = 4, horizontalPadding = 6, verticalPadding = 8, onClick = onClick) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(38.dp)) {
                val bounds = stroke.outline.getBounds()
                val scale = size.minDimension / maxOf(bounds.width, bounds.height, 1f)
                withTransform({
                    translate(center.x - bounds.center.x * scale, center.y + bounds.center.y * scale)
                    scale(scale, -scale, pivot = Offset.Zero)
                }) { drawPath(stroke.outline, ink) }
            }
        }
        StudyText(stringResource(R.string.hanzi_stroke_number, index + 1), Modifier.fillMaxWidth(),
            size = 12, lineHeight = 17, weight = FontWeight.Bold, align = TextAlign.Center)
    }
}

@Composable
private fun StrokeBoard(strokes: List<CharacterStroke>, active: Int, progress: () -> Float, label: String) {
    val guide = StudyColor.Border.resolve()
    val ink = StudyColor.Heading.resolve()
    val accent = StudyColor.Blue.resolve()
    val edge = StudyColor.Primary.resolve()
    val median = remember(strokes, active) { PathMeasure(strokes[active].medianPath.asAndroidPath(), false) }
    val reveal = remember { android.graphics.Path() }
    val shape = RoundedCornerShape(16.dp)
    Canvas(Modifier.widthIn(max = 300.dp).fillMaxWidth().aspectRatio(1f)
        .clip(shape).border(1.dp, edge, shape).semantics { contentDescription = label }) {
        val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()))
        val end = Offset(size.width, size.height)
        val topRight = Offset(size.width, 0f)
        val bottomLeft = Offset(0f, size.height)
        drawLine(guide, Offset.Zero, end, pathEffect = dash)
        drawLine(guide, topRight, bottomLeft, pathEffect = dash)
        drawLine(guide, Offset(center.x, 0f), Offset(center.x, size.height), pathEffect = dash)
        drawLine(guide, Offset(0f, center.y), Offset(size.width, center.y), pathEffect = dash)

        val fraction = (progress() - active).coerceIn(0f, 1f)
        withCharacterCoordinates {
            strokes.forEachIndexed { index, stroke ->
                val color: Color = when {
                    index < active -> ink
                    index == active && fraction == 1f -> accent
                    else -> guide
                }
                drawPath(stroke.outline, color)
            }
            if (fraction > 0f && fraction < 1f) {
                reveal.rewind()
                if (median.getSegment(0f, median.length * fraction, reveal, true)) {
                    clipPath(strokes[active].outline) {
                        drawPath(reveal.asComposePath(), accent,
                            style = Stroke(width = 200f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
        }
    }
}
