package com.example.languagelearning.feature.hanzi

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.feature.hanzi.navigation.HanziRoutes
import com.example.languagelearning.feature.hanzi.navigation.hanziRoute
import com.example.languagelearning.feature.hanzi.screens.*

@Composable
internal fun HanziStudyRoute(viewModel: RadicalGuideViewModel, route: String, actions: ScreenActions, character: String?) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel, state.accountId) { viewModel.loadStudyContent() }
    val content = state.studyContent
    if (route == HanziRoutes.Library) {
        V2Screen(route, actions, V2Bindings(
            texts = mapOf(
                "310:6518" to stringResource(R.string.hanzi_study_characters),
                "I310:6466;264:2771" to content?.let {
                    stringResource(R.string.hanzi_common_radical_count, it.commonRadicals.size)
                }.orEmpty(),
            ),
            slots = mapOf("Characters" to {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RequestStatus(content == null && state.studyError == null, state.studyError,
                        stringResource(R.string.remote_retry), viewModel::loadStudyContent)
                    content?.characters.orEmpty().chunked(3).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { entry ->
                                StudyPanel(Modifier.weight(1f), color = StudyColor.Surface, gap = 2, horizontalPadding = 4,
                                    border = StudyColor.Border, onClick = {
                                        actions.navigate(hanziRoute(HanziRoutes.CharacterDetails, entry.character))
                                    }) {
                                    StudyText(entry.character, Modifier.fillMaxWidth(), size = 36, lineHeight = 44, align = TextAlign.Center)
                                    StudyText(entry.pinyin, Modifier.fillMaxWidth(), size = 14, weight = FontWeight.Bold, align = TextAlign.Center)
                                    StudyText(entry.meaning, Modifier.fillMaxWidth(), size = 12, align = TextAlign.Center, color = StudyColor.Muted)
                                }
                            }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }),
        ))
        return
    }

    val entry = content?.let { catalog ->
        catalog.characters.firstOrNull { it.character == (character ?: catalog.defaultCharacter) }
    }
    if (entry == null) {
        StudyScreen {
            V2TopBar(stringResource(R.string.v2_hanzi_01_001), stringResource(R.string.hanzi_reference_practice), actions.back)
            RequestStatus(content == null && state.studyError == null, state.studyError,
                stringResource(R.string.remote_retry), viewModel::loadStudyContent)
            if (content != null) StudyText(stringResource(R.string.hanzi_stroke_unavailable, character.orEmpty()))
        }
        return
    }

    val symbol = entry.character
    val title = "$symbol · ${entry.pinyin}"
    if (route == HanziRoutes.CharacterDetails) {
        val count = stringResource(R.string.hanzi_stroke_count, entry.strokes.size)
        V2Screen(route, actions, V2Bindings(
            preserveGeometry = true,
            texts = mapOf(
                "I310:6550;263:2815" to title, "I310:6550;263:2821" to count,
                "Char" to symbol, "I310:6577;263:2777" to count, "I310:6585;263:2777" to entry.meaning,
            ),
            handlers = mapOf(
                "310:6614" to { actions.navigate(hanziRoute(HanziRoutes.StrokeOrder, symbol)) },
                "310:6616" to { actions.navigate(hanziRoute(HanziRoutes.Trace, symbol)) },
            ),
            hidden = setOf("Word / 女", "Word / 子"),
            slots = mapOf("Section label" to {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    entry.radicals.forEach { radical ->
                        val guide = content?.commonRadicals?.firstOrNull { it.symbol == radical }?.guide ?: radical
                        StudyNavigationRow(stringResource(R.string.hanzi_radical_link, radical), "",
                            { actions.navigate(hanziRoute(HanziRoutes.FemaleRadical, guide)) })
                    }
                }
            }),
        ))
        return
    }

    val strokes = remember(entry) {
        runCatching {
            entry.strokes.map { stroke ->
                CharacterStroke(PathParser().parsePathString(stroke.outline).toPath(),
                    stroke.median.map { point -> Offset(point.x.toFloat(), point.y.toFloat()) })
            }
        }.getOrDefault(emptyList())
    }
    when {
        strokes.isEmpty() -> CharacterStrokeStatus(symbol, title, stringResource(R.string.hanzi_reference_practice), false, actions)
        route == HanziRoutes.StrokeOrder -> key(symbol) { StrokeOrderPlayer(symbol, title, strokes, actions) }
        else -> HanziWritingScreen(
            route, actions, symbol, title, strokes.size, entry.meaning,
            stringResource(R.string.hanzi_pinyin_tone, entry.pinyin, entry.tone),
            radical = entry.radicals.firstOrNull() ?: symbol,
            guideContent = { CharacterTraceGuide(symbol, strokes) },
            referenceStrokes = if (route == HanziRoutes.Trace) remember(strokes) {
                strokes.map { stroke -> stroke.median.map { point -> normalizedCharacterPoint(point.x, point.y) } }
            } else null,
        )
    }
}
