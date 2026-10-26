package com.example.languagelearning.feature.hanzi.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.hanzi.navigation.HanziRoutes

/** Local handwriting surface; the source feedback routes remain demonstration states. */
@Composable
fun HanziScreen(route: String, actions: ScreenActions = ScreenActions.Preview) {
    val strokes = remember(route) { mutableStateListOf<List<Offset>>() }
    var current by remember(route) { mutableStateOf(emptyList<Offset>()) }
    var cleared by remember(route) { mutableStateOf(false) }
    var showGuide by remember(route) { mutableStateOf(true) }
    val editable = route in setOf(HanziRoutes.Trace, HanziRoutes.WrongDirection, HanziRoutes.WriteFromMemory)
    V2Screen(route, actions, V2Bindings(
        handlers = mapOf(
            "Tool / Hoàn tác" to { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) else cleared = true },
            "Tool / Xóa" to { strokes.clear(); current = emptyList(); cleared = true },
            "Tool / Ẩn nét mẫu" to { showGuide = !showGuide },
        ),
        texts = mapOf("Ẩn nét mẫu" to if (showGuide) "Ẩn nét mẫu" else "Hiện nét mẫu"),
        slots = if (!editable) emptyMap() else mapOf("Pad" to {
            val ink = StudyColor.SuccessInk.resolve()
            Box(Modifier.widthIn(max = 300.dp).fillMaxWidth().aspectRatio(1f)) {
                V2Part(route, "Pad", Modifier.fillMaxSize(), V2Bindings(slots = buildMap {
                    if (cleared) put("Learner ink", {})
                    if (!showGuide) put("Char", {})
                }))
                Canvas(Modifier.fillMaxSize().semantics { contentDescription = "Vùng viết chữ Hán"; stateDescription = "${strokes.size} nét mới" }
                    .pointerInput(route) {
                        detectDragGestures(onDragStart = { current = listOf(it) },
                            onDragEnd = { if (current.isNotEmpty()) strokes.add(current); current = emptyList() },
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
