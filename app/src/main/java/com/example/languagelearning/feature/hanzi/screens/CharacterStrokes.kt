package com.example.languagelearning.feature.hanzi.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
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
