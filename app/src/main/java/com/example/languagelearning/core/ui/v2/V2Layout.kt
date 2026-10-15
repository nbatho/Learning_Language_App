package com.example.languagelearning.core.ui.v2

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import com.example.languagelearning.core.ui.theme.StudyColor

/** Compiled, native layout values from the V2 handoff. Sizes are dp; text remains scalable sp. */
internal data class V2Layout(
    val id: String, val name: String = "", val kind: String = "column",
    val width: Float = 0f, val height: Float = 0f,
    val horizontal: String = "HUG", val vertical: String = "HUG",
    val gap: Float = 0f, val padding: List<Float> = listOf(0f, 0f, 0f, 0f),
    val main: String = "MIN", val cross: String = "MIN",
    val fill: StudyColor = StudyColor.Transparent, val stroke: StudyColor = StudyColor.Transparent,
    val border: List<Float> = listOf(0f, 0f, 0f, 0f), val radius: Float = 0f,
    val opacity: Float = 1f, val wrap: Boolean = false,
    val corners: List<Float> = emptyList(),
    @param:StringRes val text: Int = 0, val size: Float = 16f, val line: Float = 24f,
    val weight: Int = 500, val hanzi: Boolean = false, val align: String = "LEFT",
    val asset: String = "", val action: String = "", val x: Float = 0f, val y: Float = 0f,
    val children: List<V2Layout> = emptyList(),
)

data class V2Input(val value: String, val change: (String) -> Unit, val error: String? = null)

/** Bind presentation to existing ViewModels without allowing prototype links to submit forms. */
data class V2Bindings(
    val fields: Map<String, V2Input> = emptyMap(),
    val handlers: Map<String, () -> Unit> = emptyMap(),
    val texts: Map<String, String> = emptyMap(),
    val selected: Map<String, Boolean> = emptyMap(),
    val slots: Map<String, @Composable () -> Unit> = emptyMap(),
    val busy: Boolean = false, val error: String? = null, val message: String? = null,
)
