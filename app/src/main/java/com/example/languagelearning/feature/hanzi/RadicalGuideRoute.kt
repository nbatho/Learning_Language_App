package com.example.languagelearning.feature.hanzi

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.DrawingPoint
import com.example.languagelearning.domain.model.RadicalGuide
import com.example.languagelearning.feature.hanzi.navigation.HanziRoutes
import com.example.languagelearning.feature.hanzi.navigation.hanziRoute
import com.example.languagelearning.feature.hanzi.navigation.radicalWritingRoute
import com.example.languagelearning.feature.hanzi.screens.HanziWritingScreen
import com.example.languagelearning.feature.hanzi.screens.normalizedCharacterPoint

/** HANZI-09: step-by-step stroke order of the selected radical. */
@Composable
internal fun RadicalGuideRoute(viewModel: RadicalGuideViewModel, chinese: Boolean, actions: ScreenActions, character: String?) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel, chinese, character) { if (chinese && character != null) viewModel.open(character) }
    val guide = state.guide.takeIf { character != null && state.requestedCharacter == character }
    var showingStrokes by remember(character) { mutableStateOf(false) }
    if (chinese && character == "女" && !showingStrokes) {
        V2Screen(HanziRoutes.FemaleRadical, actions, V2Bindings(
            preserveGeometry = true,
            handlers = mapOf(
                "Right" to { showingStrokes = true },
                "Char / 好" to { actions.navigate(hanziRoute(HanziRoutes.CharacterDetails, "好")) },
                "Char / 妈" to { actions.navigate(hanziRoute(HanziRoutes.CharacterDetails, "妈")) },
                "Char / 她" to { actions.navigate(hanziRoute(HanziRoutes.CharacterDetails, "她")) },
                "310:7127" to { actions.navigate(radicalWritingRoute(HanziRoutes.Trace, character)) },
            ),
        ))
        return
    }
    BackHandler(enabled = showingStrokes) { showingStrokes = false }
    val back = if (showingStrokes) ({ showingStrokes = false }) else actions.back
    StudyScreen(footer = if (guide == null) null else ({
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudyButton(stringResource(R.string.radical_previous), viewModel::previousStroke, Modifier.weight(1f),
                    background = StudyColor.Surface, foreground = StudyColor.Heading, enabled = state.step > 0)
                StudyButton(stringResource(R.string.radical_next), viewModel::nextStroke, Modifier.weight(1f),
                    enabled = state.step < guide.strokes.size)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StudyButton(stringResource(R.string.radical_show_all), viewModel::showAll, Modifier.weight(1f),
                    background = StudyColor.Surface, foreground = StudyColor.Heading)
                StudyButton(stringResource(R.string.radical_replay), viewModel::restart, Modifier.weight(1f),
                    background = StudyColor.Surface, foreground = StudyColor.Heading)
            }
        }
    })) {
        V2TopBar(stringResource(R.string.radical_context), guide?.let { stringResource(R.string.radical_detail_title, it.symbol) }
            ?: stringResource(R.string.radical_title), back)
        if (!chinese) { StudyText(stringResource(R.string.radical_chinese_only), color = StudyColor.Muted); return@StudyScreen }
        RequestStatus(state.guideLoading, state.guideError, stringResource(R.string.remote_retry), viewModel::retry)
        if (guide == null) {
            if (!state.guideLoading && state.guideError == null) StudyText(stringResource(R.string.radical_no_selection), color = StudyColor.Muted)
            return@StudyScreen
        }
        StudyText(stringResource(R.string.radical_item, guide.radicalNumber, guide.strokeCount), color = StudyColor.Muted)
        if (guide.variants.isNotEmpty()) StudyText(stringResource(R.string.radical_variants, guide.variants.joinToString("  ")), color = StudyColor.Muted)
        StrokePlayer(guide, state.step)
        val current = guide.strokes.getOrNull(state.step - 1)
        StudyText(if (state.step == 0) stringResource(R.string.radical_start_hint)
            else stringResource(R.string.radical_step, state.step, guide.strokes.size), weight = FontWeight.Bold)
        current?.let { StudyText(it.instruction) }
        if (state.step == guide.strokes.size) StudyText(stringResource(R.string.radical_done), color = StudyColor.Muted)
        guide.guidance.forEach { StudyText("• $it", size = 14, lineHeight = 20, color = StudyColor.Muted) }
        StudyButton(stringResource(R.string.hanzi_trace_guide), {
            actions.navigate(radicalWritingRoute(HanziRoutes.Trace, guide.character))
        }, background = StudyColor.Surface)
        StudyButton(stringResource(R.string.hanzi_memory_guide), {
            actions.navigate(radicalWritingRoute(HanziRoutes.WriteFromMemory, guide.character))
        }, background = StudyColor.Surface)
    }
}

@Composable
internal fun RadicalWritingRoute(viewModel: RadicalGuideViewModel, actions: ScreenActions, character: String?, trace: Boolean) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel, character) { if (character != null) viewModel.open(character) }
    val guide = state.guide.takeIf { character != null && state.requestedCharacter == character }
    if (guide == null) {
        StudyScreen {
            V2TopBar(stringResource(R.string.hanzi_reference_practice),
                stringResource(if (trace) R.string.hanzi_trace_guide else R.string.hanzi_memory_guide), actions.back)
            RequestStatus(state.guideLoading, state.guideError, stringResource(R.string.remote_retry), viewModel::retry)
            if (character == null) {
                StudyNavigationRow(stringResource(R.string.radical_title), stringResource(R.string.radical_no_selection),
                    { actions.replace(HanziRoutes.Radicals) })
            }
        }
        return
    }

    HanziWritingScreen(
        route = if (trace) HanziRoutes.Trace else HanziRoutes.WriteFromMemory,
        actions = actions,
        symbol = guide.symbol,
        title = stringResource(R.string.radical_detail_title, guide.symbol),
        totalStrokes = guide.strokeCount,
        meaning = stringResource(R.string.hanzi_memory_radical, guide.radicalNumber),
        pronunciation = stringResource(R.string.hanzi_stroke_count, guide.strokeCount),
        guideContent = { StrokePlayer(guide, step = 0, showBorder = false) },
        referenceStrokes = if (!trace) null else guide.strokes.map { stroke ->
            stroke.median.map { point -> normalizedCharacterPoint(point.x.toFloat(), point.y.toFloat()) }
        },
    )
}
/**
 * Draws in the Hanzi Writer system (1024 box, y up, baseline 900): screenY = (900 - y) * size / 1024.
 * Every outline is shown faintly, finished strokes are filled, and the newest stroke is traced
 * along its median with its start point numbered.
 */
@Composable
private fun StrokePlayer(guide: RadicalGuide, step: Int, showBorder: Boolean = true) {
    val outlines = remember(guide.guideId) {
        guide.strokes.map { stroke -> runCatching { PathParser().parsePathString(stroke.path).toPath() }.getOrNull() }
    }
    val trace = remember(guide.guideId, step) { Animatable(0f) }
    LaunchedEffect(guide.guideId, step) { if (step > 0) trace.animateTo(1f, tween(700, easing = LinearEasing)) }
    val template = StudyColor.Border.resolve()
    val ink = StudyColor.Heading.resolve()
    val accent = StudyColor.Primary.resolve()
    val label = stringResource(R.string.radical_canvas, guide.symbol, step)
    Box(Modifier.fillMaxWidth(), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Canvas(Modifier.widthIn(max = 320.dp).fillMaxWidth().aspectRatio(1f).semantics { contentDescription = label }) {
            if (showBorder) drawRect(template, style = Stroke(2.dp.toPx()))
            val scale = size.width / 1024f
            val matrix = android.graphics.Matrix().apply { setScale(scale, -scale); postTranslate(0f, 900f * scale) }
            outlines.forEachIndexed { index, outline ->
                outline ?: return@forEachIndexed
                val path = android.graphics.Path(outline.asAndroidPath()).apply { transform(matrix) }
                val fill = when {
                    index < step - 1 -> ink
                    index == step - 1 -> accent
                    else -> template
                }
                val paint = android.graphics.Paint().apply {
                    isAntiAlias = true
                    style = android.graphics.Paint.Style.FILL
                    color = fill.toArgb()
                }
                drawContext.canvas.nativeCanvas.drawPath(path, paint)
            }
            guide.strokes.getOrNull(step - 1)?.let { stroke -> traceMedian(stroke.median, trace.value, scale, ink) }
        }
    }
}

private fun DrawScope.traceMedian(median: List<DrawingPoint>, progress: Float, scale: Float, color: Color) {
    fun screen(point: DrawingPoint) = Offset(point.x.toFloat() * scale, (900f - point.y.toFloat()) * scale)
    val points = median.map(::screen)
    if (points.isEmpty()) return
    drawCircle(color, radius = 6.dp.toPx(), center = points.first())
    if (points.size < 2) return
    val lengths = points.zipWithNext { a, b -> (b - a).getDistance() }
    var remaining = lengths.sum() * progress
    val path = Path().apply { moveTo(points.first().x, points.first().y) }
    for ((index, length) in lengths.withIndex()) {
        val from = points[index]; val to = points[index + 1]
        if (remaining >= length) { path.lineTo(to.x, to.y); remaining -= length }
        else { val t = if (length == 0f) 0f else remaining / length; path.lineTo(from.x + (to.x - from.x) * t, from.y + (to.y - from.y) * t); break }
    }
    drawPath(path, color, style = Stroke(4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}
