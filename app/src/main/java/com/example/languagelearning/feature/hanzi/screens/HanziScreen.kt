package com.example.languagelearning.feature.hanzi.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.components.StudyButton
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.hanzi.navigation.HanziRoutes

/** Luyện viết chữ Hán với thao tác hoàn tác, xóa nét và ẩn mẫu. */
@Composable
fun HanziScreen(route: String, actions: ScreenActions = ScreenActions.Preview) {
    val strokes = remember(route) { mutableStateListOf<List<Offset>>() }
    var current by remember(route) { mutableStateOf(emptyList<Offset>()) }
    val tracing = route == HanziRoutes.Trace
    var showGuide by remember(route) { mutableStateOf(tracing) }
    var comparing by remember(route) { mutableStateOf(false) }
    val editable = tracing || route == HanziRoutes.WriteFromMemory
    val guide = stringResource(R.string.hanzi_reference_character)
    V2Screen(route, actions, V2Bindings(
        handlers = mapOf(
            "Tool / Hoàn tác" to { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
            "Tool / Xóa" to { strokes.clear(); current = emptyList(); showGuide = tracing; comparing = false },
            "Tool / Ẩn nét mẫu" to { showGuide = !showGuide; comparing = false },
        ),
        texts = mapOf(
            "Ẩn nét mẫu" to if (showGuide) "Ẩn nét mẫu" else "Hiện nét mẫu",
            "I310:6888;263:2815" to stringResource(R.string.hanzi_reference_practice),
        ),
        slots = if (!editable) emptyMap() else mapOf(
            "Demo link" to {},
            "V2/Banner" to {},
            "310:6904" to {},
            "Right" to { StudyText(stringResource(R.string.hanzi_stroke_count, strokes.size), size = 14) },
            "Primary action" to {
                StudyButton(
                    stringResource(if (comparing) R.string.hanzi_hide_reference else R.string.hanzi_compare_reference),
                    onClick = { comparing = !comparing; showGuide = comparing },
                    enabled = strokes.isNotEmpty(),
                )
            },
            "Pad" to {
            val ink = StudyColor.SuccessInk.resolve()
            Box(Modifier.widthIn(max = 300.dp).fillMaxWidth().aspectRatio(1f)) {
                V2Part(route, "Pad", Modifier.fillMaxSize(), V2Bindings(slots = buildMap {
                    put("Learner ink", {})
                    put("Char", {})
                }))
                if (showGuide && (tracing || strokes.isNotEmpty())) {
                    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        val fontSize = with(androidx.compose.ui.platform.LocalDensity.current) { (maxWidth * 0.72f).toSp() }
                        val guideColor = (if (comparing) StudyColor.BlueInk else StudyColor.Muted).resolve()
                        Text(guide, color = guideColor.copy(alpha = if (comparing) 0.55f else 0.24f),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = fontSize, lineHeight = fontSize))
                    }
                }
                Canvas(Modifier.fillMaxSize().semantics { contentDescription = "Vùng viết chữ Hán"; stateDescription = "${strokes.size} nét mới" }
                    .pointerInput(route) {
                        detectDragGestures(onDragStart = { current = listOf(it) },
                            onDragEnd = { if (current.size > 1) strokes.add(current); current = emptyList() },
                            onDragCancel = { current = emptyList() }) { change, _ ->
                            change.consume(); current = current + change.position
                        }
                    }) {
                    (strokes + listOf(current)).filter { it.size > 1 }.forEach { points ->
                        val path = Path().apply { moveTo(points[0].x, points[0].y); points.drop(1).forEach { lineTo(it.x, it.y) } }
                        drawPath(path, ink, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
        }),
    ))
}
