package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.theme.*

/** Auto-height layout shared by cards, feedback, flashcards and settings groups. */
@Composable
fun StudyPanel(modifier: Modifier = Modifier, color: StudyColor = StudyColor.Transparent,
    border: StudyColor? = null, radius: Int = 16, gap: Int = 8,
    horizontalPadding: Int = 16, verticalPadding: Int = 16, onClick: (() -> Unit)? = null,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(radius.dp)
    var panel = modifier.fillMaxWidth().clip(shape).background(color.resolve())
    val panelBorder = border ?: when {
        color == StudyColor.Primary -> StudyColor.PrimaryEdge
        color == StudyColor.Surface && radius > 0 && gap == 8 && horizontalPadding == 16 -> StudyColor.Border
        else -> null
    }
    if (panelBorder != null) panel = panel.border(2.dp, panelBorder.resolve(), shape)
    if (onClick != null) panel = panel.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick)
    Column(panel.padding(horizontalPadding.dp, verticalPadding.dp),
        verticalArrangement = Arrangement.spacedBy(gap.dp, verticalAlignment), content = content)
}
