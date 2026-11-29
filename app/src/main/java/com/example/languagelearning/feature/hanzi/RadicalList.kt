package com.example.languagelearning.feature.hanzi

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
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

private data class CommonRadical(val symbol: String, val strokeCount: Int, val guide: String = symbol)

private val commonRadicals = listOf(
    CommonRadical("女", 3), CommonRadical("子", 3), CommonRadical("口", 3),
    CommonRadical("亻", 2, "人"), CommonRadical("氵", 3, "水"), CommonRadical("木", 4),
    CommonRadical("日", 4), CommonRadical("忄", 3, "心"), CommonRadical("讠", 2, "言"),
)
internal val commonRadicalCount = commonRadicals.size

private val strokeFilters = mapOf(0 to "310:7023", 2 to "310:7025", 3 to "310:7027", 4 to "310:7029")

@Composable
internal fun RadicalListRoute(viewModel: RadicalGuideViewModel, chinese: Boolean, actions: ScreenActions) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var filter by rememberSaveable { mutableIntStateOf(0) }
    var showCatalog by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(viewModel, chinese, showCatalog) {
        if (chinese && showCatalog) viewModel.load()
    }

    val route = HanziRoutes.Radicals
    val visible = commonRadicals.filter { filter == 0 || it.strokeCount == filter }
    val catalogButton = stringResource(R.string.hanzi_open_radical_catalog)
    val badge = stringResource(R.string.hanzi_radical_count, visible.size)

    V2Screen(route, actions, V2Bindings(
        preserveGeometry = true,
        texts = mapOf("I310:7004;263:2821" to badge),
        handlers = strokeFilters.map { (count, id) -> id to { filter = count } }.toMap(),
        selected = strokeFilters.map { (count, id) -> id to (count == filter) }.toMap(),
        hidden = if (chinese) emptySet() else setOf("Chips", "310:7021"),
        slots = mapOf("Characters" to {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (chinese) {
                    RadicalGrid(visible) { radical ->
                        val part = "Char / ${radical.symbol}"
                        V2Part(route, part, Modifier.fillMaxWidth(), V2Bindings(
                            preserveGeometry = true,
                            handlers = mapOf(part to {
                                actions.navigate(hanziRoute(HanziRoutes.FemaleRadical, radical.guide))
                            }),
                        ))
                    }
                    if (filter == 0) {
                        if (showCatalog) {
                            RadicalGrid(state.radicals) { radical ->
                                StudyPanel(
                                    color = StudyColor.Surface, border = StudyColor.Border,
                                    gap = 0, horizontalPadding = 8, verticalPadding = 12,
                                    onClick = { actions.navigate(hanziRoute(HanziRoutes.FemaleRadical, radical.character)) },
                                ) {
                                    StudyText(radical.symbol, Modifier.fillMaxWidth(), size = 40, lineHeight = 52,
                                        color = StudyColor.Heading, align = TextAlign.Center)
                                    StudyText(stringResource(R.string.radical_item, radical.radicalNumber, radical.strokeCount),
                                        Modifier.fillMaxWidth(), size = 12, lineHeight = 16, align = TextAlign.Center)
                                }
                            }
                            RequestStatus(state.loading, state.error, stringResource(R.string.remote_retry),
                                viewModel::retryList, loadingMessage = stringResource(R.string.radical_loading))
                            if (state.nextCursor != null && !state.loading && state.error == null) {
                                StudyButton(stringResource(R.string.radical_load_more), viewModel::loadMore,
                                    background = StudyColor.Surface)
                            }
                        } else {
                            StudyButton(catalogButton, { showCatalog = true }, background = StudyColor.Surface,
                                border = StudyColor.Border)
                        }
                    }
                } else {
                    StudyText(stringResource(R.string.radical_chinese_only), color = StudyColor.Muted)
                }
            }
        }),
    ))
}

@Composable
private fun <T> RadicalGrid(items: List<T>, card: @Composable (T) -> Unit) {
    items.chunked(3).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { entry -> Box(Modifier.weight(1f)) { card(entry) } }
            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}
