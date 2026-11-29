package com.example.languagelearning.feature.hanzi.screens

import android.content.res.AssetManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.StudyScreen
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.core.ui.v2.V2TopBar
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject

internal data class CharacterStroke(val outline: Path, val median: List<Offset>) {
    val medianPath = Path().apply {
        moveTo(median.first().x, median.first().y)
        for (index in 1 until median.size) lineTo(median[index].x, median[index].y)
    }
}

private const val CharacterSize = 1024f
private const val CharacterBaseline = 900f

internal fun normalizedCharacterPoint(x: Float, y: Float) =
    Offset(x / CharacterSize, (CharacterBaseline - y) / CharacterSize)

/** Null while loading, empty when the requested character has no readable stroke data. */
@Composable
internal fun rememberCharacterStrokes(symbol: String): List<CharacterStroke>? {
    val assets = LocalContext.current.assets
    return key(assets, symbol) {
        produceState<List<CharacterStroke>?>(null) {
            value = withContext(Dispatchers.IO) {
                try {
                    assets.characterStrokes(symbol)
                } catch (_: IOException) {
                    emptyList()
                } catch (_: JSONException) {
                    emptyList()
                }
            }
        }.value
    }
}

private fun AssetManager.characterStrokes(symbol: String): List<CharacterStroke> {
    val json = open("hanzi/lesson-strokes.json").bufferedReader().use { JSONObject(it.readText()) }
    val character = json.getJSONObject("characters").optJSONObject(symbol) ?: return emptyList()
    val outlines = character.getJSONArray("strokes")
    val medians = character.getJSONArray("medians")
    return List(outlines.length()) { index ->
        val points = medians.getJSONArray(index)
        if (points.length() == 0) throw JSONException("Empty median for $symbol at index $index")
        val median = List(points.length()) { pointIndex ->
            val point = points.getJSONArray(pointIndex)
            Offset(point.getDouble(0).toFloat(), point.getDouble(1).toFloat())
        }
        CharacterStroke(PathParser().parsePathString(outlines.getString(index)).toPath(), median)
    }
}

@Composable
internal fun CharacterStrokeStatus(symbol: String, title: String, heading: String, loading: Boolean, actions: ScreenActions) {
    StudyScreen {
        V2TopBar(heading, title, actions.back)
        StudyText(
            if (loading) stringResource(R.string.hanzi_stroke_loading)
            else stringResource(R.string.hanzi_stroke_unavailable, symbol),
            color = StudyColor.Muted,
        )
    }
}

@Composable
internal fun CharacterTraceGuide(symbol: String, strokes: List<CharacterStroke>) {
    val guide = StudyColor.Border.resolve()
    val label = stringResource(R.string.hanzi_trace_template, symbol)
    Canvas(Modifier.fillMaxSize().semantics { contentDescription = label }) {
        withCharacterCoordinates {
            strokes.forEach { drawPath(it.outline, guide) }
        }
    }
}

/** Hanzi Writer uses a 1024-unit square with an upward y-axis and a 900-unit baseline. */
internal fun DrawScope.withCharacterCoordinates(draw: DrawScope.() -> Unit) {
    val scale = size.minDimension / CharacterSize
    withTransform({
        translate(top = CharacterBaseline * scale)
        scale(scale, -scale, pivot = Offset.Zero)
    }, draw)
}
