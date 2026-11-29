package com.example.languagelearning.feature.hanzi.screens

import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.StudyButton
import com.example.languagelearning.core.ui.components.StudyProgress
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.hanzi.commonRadicalCount
import com.example.languagelearning.feature.hanzi.navigation.HanziRoutes
import com.example.languagelearning.feature.hanzi.navigation.hanziRoute
import java.util.Locale

private data class LessonCharacter(
    val symbol: String,
    @param:StringRes val pinyin: Int,
    @param:StringRes val meaning: Int,
    val tone: Int,
    val strokes: Int,
    val radical: String,
)

private val lessonCharacters = listOf(
    LessonCharacter("你", R.string.v2_hanzi_01_014, R.string.v2_hanzi_01_015, 3, 7, "亻"),
    LessonCharacter("好", R.string.v2_hanzi_01_017, R.string.v2_hanzi_01_018, 3, 6, "女"),
    LessonCharacter("我", R.string.v2_hanzi_01_020, R.string.v2_hanzi_01_021, 3, 7, "戈"),
    LessonCharacter("是", R.string.v2_hanzi_01_023, R.string.v2_hanzi_01_024, 4, 9, "日"),
    LessonCharacter("学", R.string.v2_hanzi_01_026, R.string.v2_hanzi_01_027, 2, 8, "子"),
    LessonCharacter("生", R.string.v2_hanzi_01_029, R.string.v2_hanzi_01_030, 1, 5, "生"),
    LessonCharacter("妈", R.string.v2_hanzi_09_013, R.string.v2_hanzi_09_014, 1, 6, "女"),
    LessonCharacter("她", R.string.v2_hanzi_09_016, R.string.v2_hanzi_09_017, 1, 6, "女"),
)
private val defaultCharacter = lessonCharacters[1]

internal fun isLessonCharacter(symbol: String?) = lessonCharacters.any { it.symbol == symbol }

@Composable
fun HanziScreen(route: String, actions: ScreenActions = ScreenActions.Preview, character: String? = null) {
    val entry = lessonCharacters.firstOrNull { it.symbol == character } ?: defaultCharacter
    val title = "${entry.symbol} · ${stringResource(entry.pinyin)}"
    val count = stringResource(R.string.hanzi_stroke_count, entry.strokes)
    when (route) {
        HanziRoutes.Library -> V2Screen(route, actions, V2Bindings(
            preserveGeometry = true,
            texts = mapOf("I310:6466;264:2771" to stringResource(R.string.hanzi_common_radical_count, commonRadicalCount)),
            handlers = lessonCharacters.take(6).associate { item ->
                "Char / ${item.symbol}" to {
                    actions.navigate(hanziRoute(HanziRoutes.CharacterDetails, item.symbol))
                }
            },
        ))
        HanziRoutes.CharacterDetails -> V2Screen(route, actions, V2Bindings(
            preserveGeometry = true,
            texts = mapOf(
                "I310:6550;263:2815" to title, "I310:6550;263:2821" to count,
                "Char" to entry.symbol, "I310:6577;263:2777" to count,
                "I310:6585;263:2777" to stringResource(entry.meaning),
            ),
            handlers = mapOf(
                "Word / 女" to { actions.navigate(hanziRoute(HanziRoutes.FemaleRadical, "女")) },
                "Word / 子" to { actions.navigate(hanziRoute(HanziRoutes.FemaleRadical, "子")) },
                "310:6614" to { actions.navigate(hanziRoute(HanziRoutes.StrokeOrder, entry.symbol)) },
                "310:6616" to { actions.navigate(hanziRoute(HanziRoutes.Trace, entry.symbol)) },
            ),
            hidden = if (entry == defaultCharacter) emptySet() else setOf("Section label", "Word / 女", "Word / 子"),
        ))
        HanziRoutes.StrokeOrder -> {
            val symbol = character ?: defaultCharacter.symbol
            StrokeOrderScreen(symbol, if (symbol == entry.symbol) title else symbol, actions)
        }
        HanziRoutes.Trace, HanziRoutes.WriteFromMemory -> {
            val tracing = route == HanziRoutes.Trace
            val symbol = if (tracing) character ?: entry.symbol else entry.symbol
            val strokes = if (tracing) rememberCharacterStrokes(symbol) else null
            if (tracing && strokes.isNullOrEmpty()) {
                CharacterStrokeStatus(symbol, if (symbol == entry.symbol) title else symbol,
                    stringResource(R.string.v2_hanzi_04_001), strokes == null, actions)
            } else {
                HanziWritingScreen(
                    route, actions, symbol, title, strokes?.size ?: entry.strokes, stringResource(entry.meaning),
                    stringResource(R.string.hanzi_pinyin_tone, stringResource(entry.pinyin), entry.tone),
                    radical = entry.radical,
                    guideContent = if (strokes == null) null else ({ CharacterTraceGuide(symbol, strokes) }),
                    referenceStrokes = strokes?.map { stroke ->
                        stroke.median.map { point -> normalizedCharacterPoint(point.x, point.y) }
                    },
                )
            }
        }
        else -> V2Screen(route, actions, V2Bindings(preserveGeometry = true))
    }
}

@Composable
internal fun HanziWritingScreen(
    route: String,
    actions: ScreenActions,
    symbol: String,
    title: String,
    totalStrokes: Int,
    meaning: String,
    pronunciation: String,
    radical: String = symbol,
    guideContent: (@Composable () -> Unit)? = null,
    referenceStrokes: List<List<Offset>>? = null,
) {
    val tracing = route == HanziRoutes.Trace
    val strokes = remember(route, symbol) { mutableStateListOf<List<Offset>>() }
    var current by remember(route, symbol) { mutableStateOf(emptyList<Offset>()) }
    var showGuide by remember(route, symbol) { mutableStateOf(tracing) }
    var comparing by remember(route, symbol) { mutableStateOf(false) }
    val checkedStrokes = if (comparing && !referenceStrokes.isNullOrEmpty()) {
        val written = strokes.toList()
        remember(written, referenceStrokes) { checkStrokes(written, referenceStrokes) }
    } else null
    val strokeCount = stringResource(R.string.hanzi_stroke_count, strokes.size)
    val nextStroke = stringResource(R.string.hanzi_next_stroke, strokes.size + 1)
    val hint = stringResource(when {
        comparing -> R.string.hanzi_compare_hint
        strokes.size >= totalStrokes && !referenceStrokes.isNullOrEmpty() -> R.string.hanzi_check_ready
        strokes.size >= totalStrokes -> R.string.hanzi_compare_ready
        else -> R.string.hanzi_draw_next
    })
    val check = stringResource(if (tracing) R.string.v2_hanzi_04_011 else R.string.v2_hanzi_06_010)
    val hide = stringResource(R.string.hanzi_hide_reference)
    val show = stringResource(R.string.hanzi_show_reference)
    val continueWriting = stringResource(R.string.hanzi_continue_writing)
    val speak = if (tracing) null else rememberChineseSpeech(symbol)

    V2Screen(route, actions, V2Bindings(
        preserveGeometry = true,
        hidden = setOf("Demo link"),
        handlers = buildMap {
            put("Tool / Hoàn tác") {
                strokes.removeLastOrNull()
                comparing = false
            }
            put("Tool / Xóa") {
                strokes.clear()
                current = emptyList()
                showGuide = tracing
                comparing = false
            }
            put(if (tracing) "Tool / Ẩn nét mẫu" else "Tool / Gợi ý bộ thủ") {
                showGuide = !showGuide
                comparing = false
            }
            if (speak != null) put("Listen", speak)
        },
        texts = mapOf(
            "I310:6699;263:2815" to title,
            "I310:6699;263:2821" to strokeCount,
            "I310:6888;263:2815" to stringResource(R.string.hanzi_memory_single),
            "I310:6888;263:2821" to strokeCount,
            "310:6909" to meaning,
            "310:6910" to pronunciation,
            "310:6744" to if (showGuide) hide else show,
            "310:6946" to if (showGuide) hide else stringResource(R.string.v2_hanzi_06_009),
            "I310:6745;282:4205" to when {
                comparing -> stringResource(R.string.hanzi_compare_reference)
                strokes.size >= totalStrokes && !referenceStrokes.isNullOrEmpty() ->
                    stringResource(R.string.hanzi_check_ready_title)
                strokes.size >= totalStrokes -> check
                else -> nextStroke
            },
            "I310:6745;282:4206" to hint,
        ),
        slots = buildMap {
            if (checkedStrokes != null) put("V2/Banner") {
                StrokeCheckFeedback(checkedStrokes, totalStrokes)
            }
            if (!tracing) put("310:6904") {
                StudyProgress((strokes.size.toFloat() / totalStrokes).coerceAtMost(1f))
            }
            put("Writing pad") {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(Modifier.widthIn(max = 300.dp).fillMaxWidth().aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))) {
                        val guideVisible = showGuide || comparing
                        val padRoute = if (guideVisible && guideContent == null) HanziRoutes.Trace else route
                        V2Part(padRoute, "Pad", Modifier.fillMaxSize(), V2Bindings(
                            preserveGeometry = true,
                            texts = mapOf("Char" to if (tracing || comparing) symbol else radical),
                            slots = buildMap {
                                put("Learner ink") {}
                                if (!guideVisible || guideContent != null) put("Char") {}
                            },
                        ))
                        if (guideVisible) guideContent?.invoke()
                        val ink = StudyColor.PrimaryEdge.resolve()
                        val errorInk = StudyColor.Error.resolve()
                        Canvas(Modifier.fillMaxSize()
                            .semantics {
                                contentDescription = "Vùng viết chữ Hán"
                                stateDescription = "${strokes.size} nét mới"
                            }
                            .pointerInput(route, symbol) {
                                fun normalized(point: Offset) = Offset(point.x / size.width, point.y / size.height)
                                awaitEachGesture {
                                    val down = awaitFirstDown()
                                    down.consume()
                                    comparing = false
                                    val points = mutableListOf(normalized(down.position))
                                    current = points.toList()
                                    try {
                                        while (true) {
                                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
                                            if (change == null || change.isConsumed) break
                                            change.consume()
                                            val point = normalized(change.position)
                                            if (point != points.last()) {
                                                points.add(point)
                                                current = points.toList()
                                            }
                                            if (!change.pressed) {
                                                strokes.add(points)
                                                break
                                            }
                                        }
                                    } finally {
                                        current = emptyList()
                                    }
                                }
                            }) {
                            (strokes + listOf(current)).filter { it.isNotEmpty() }.forEachIndexed { index, points ->
                                val color = if (checkedStrokes != null && !checkedStrokes.getOrNull(index).isCorrectAt(index)) errorInk else ink
                                val path = Path().apply {
                                    moveTo(points.first().x * size.width, points.first().y * size.height)
                                    points.drop(1).forEach { lineTo(it.x * size.width, it.y * size.height) }
                                }
                                if (points.size == 1) {
                                    drawCircle(color, radius = 4.dp.toPx(),
                                        center = Offset(points.first().x * size.width, points.first().y * size.height))
                                } else drawPath(path, color, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                            }
                        }
                    }
                }
            }
            put("Primary action") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (comparing && !tracing) {
                        StudyText(hint, size = 13, lineHeight = 18)
                    }
                    StudyButton(if (comparing) continueWriting else check, { comparing = !comparing }, enabled = strokes.isNotEmpty())
                }
            }
        },
    ))
}

@Composable
private fun rememberChineseSpeech(symbol: String): () -> Unit {
    val context = LocalContext.current
    var speech by remember(context) { mutableStateOf<TextToSpeech?>(null) }
    var ready by remember(context) { mutableStateOf(false) }
    DisposableEffect(context) {
        val engine = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
        }
        speech = engine
        onDispose {
            engine.shutdown()
            speech = null
            ready = false
        }
    }
    val unavailable = stringResource(R.string.dict_audio_error)
    return {
        val engine = speech
        if (engine == null || !ready || engine.setLanguage(Locale.SIMPLIFIED_CHINESE) < TextToSpeech.LANG_AVAILABLE ||
            engine.speak(symbol, TextToSpeech.QUEUE_FLUSH, null, symbol) == TextToSpeech.ERROR) {
            Toast.makeText(context, unavailable, Toast.LENGTH_SHORT).show()
        }
    }
}
