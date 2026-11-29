package com.example.languagelearning.core.ui.v2

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.StudyPanel
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import com.example.languagelearning.domain.model.Lexeme

@Composable
internal fun V2Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(Modifier.clip(CircleShape)
        .background((if (selected) StudyColor.Highlight else StudyColor.Surface).resolve())
        .border(2.dp, (if (selected) StudyColor.PrimaryEdge else StudyColor.Border).resolve(), CircleShape)
        .selectable(selected, role = Role.RadioButton, onClick = onClick)
        .heightIn(min = 40.dp).padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center) {
        StudyText(label, size = 14, lineHeight = 20, color = StudyColor.Heading,
            weight = if (selected) FontWeight.ExtraBold else FontWeight.Bold)
    }
}

@Composable
internal fun V2Pill(label: String, asset: String? = null) {
    Row(Modifier.background(StudyColor.Track.resolve(), CircleShape).padding(
        horizontal = if (asset == null) 10.dp else 12.dp, vertical = if (asset == null) 4.dp else 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        asset?.let { V2Asset(it, Modifier.size(18.dp)) }
        StudyText(label, size = if (asset == null) 12 else 14, lineHeight = if (asset == null) 17 else 20,
            weight = FontWeight.ExtraBold, color = StudyColor.Heading)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun V2WordRow(
    word: String, pronunciation: String?, description: String, modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null, longClickLabel: String? = null, onLongClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(16.dp)
    val row = modifier.fillMaxWidth().clip(shape).background(StudyColor.Surface.resolve())
        .border(2.dp, StudyColor.Border.resolve(), shape)
    val interaction = when {
        onLongClick != null -> row.combinedClickable(onLongClickLabel = longClickLabel,
            onLongClick = onLongClick, onClick = onClick ?: onLongClick)
        onClick != null -> row.clickable(role = Role.Button, onClick = onClick)
        else -> row
    }
    Row(interaction.heightIn(min = if (trailing == null) 62.dp else 68.dp)
        .padding(start = 14.dp, end = if (trailing == null) 14.dp else 8.dp, top = 10.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (!pronunciation.isNullOrBlank()) {
            StudyText(word, Modifier.widthIn(max = 132.dp), size = 24, lineHeight = 32,
                weight = FontWeight.Medium, color = StudyColor.Heading, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            StudyText(pronunciation?.takeIf { it.isNotBlank() } ?: word, size = 15, lineHeight = 20,
                weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            if (description.isNotBlank()) StudyText(description, size = 13, lineHeight = 18, color = StudyColor.Muted)
        }
        trailing?.invoke()
    }
}

@Composable
internal fun V2WordCard(
    lexeme: Lexeme, tag: String, front: Boolean, minHeight: Int, onPlay: (String) -> Unit,
    onFlip: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(24.dp)
    StudyPanel(Modifier.clip(shape).background(StudyColor.Outline.resolve()).padding(bottom = 4.dp)
        .heightIn(min = (minHeight - 4).dp), color = StudyColor.Surface, border = StudyColor.Outline,
        radius = 24, horizontalPadding = 20, verticalPadding = 24, gap = if (front) 14 else 10,
        onClick = onFlip, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.align(Alignment.CenterHorizontally)) { V2Pill(tag) }
        StudyText(lexeme.text, Modifier.fillMaxWidth(), size = if (front) 72 else 48,
            lineHeight = if (front) 88 else 60, weight = FontWeight.Medium,
            color = StudyColor.Heading, align = TextAlign.Center)
        val pronunciation = listOfNotNull(lexeme.pronunciation,
            lexeme.meanings.firstOrNull()?.partOfSpeech?.takeUnless { front }).joinToString(" · ")
        if (pronunciation.isNotBlank()) {
            StudyText(pronunciation, Modifier.fillMaxWidth(), size = if (front) 22 else 18,
                lineHeight = if (front) 30 else 24, weight = FontWeight.Bold, color = StudyColor.Muted,
                align = TextAlign.Center)
        }
        if (!front) {
            Spacer(Modifier.fillMaxWidth().height(2.dp).background(StudyColor.Track.resolve()))
            if (lexeme.traditional.isNotEmpty()) {
                StudyText(stringResource(R.string.dict_traditional, lexeme.traditional.joinToString(", ")),
                    Modifier.fillMaxWidth(), size = 14, lineHeight = 20, align = TextAlign.Center)
            }
            lexeme.meanings.forEach { meaning ->
                StudyText(meaning.gloss, Modifier.fillMaxWidth(), size = 28, lineHeight = 36,
                    weight = FontWeight.ExtraBold, color = StudyColor.Heading, align = TextAlign.Center)
                if (!meaning.examples.isNullOrEmpty()) {
                    StudyPanel(color = StudyColor.Track, radius = 12, horizontalPadding = 14, verticalPadding = 12, gap = 4) {
                        StudyText(stringResource(R.string.v2_review_03_008), size = 11, lineHeight = 16,
                            weight = FontWeight.ExtraBold, color = StudyColor.Muted)
                        meaning.examples.forEach { example ->
                            StudyText(example, size = 18, lineHeight = 26, weight = FontWeight.Bold, color = StudyColor.Heading)
                        }
                    }
                }
            }
        }
        lexeme.audioUrl?.let { url ->
            Row(Modifier.align(Alignment.CenterHorizontally).clip(CircleShape)
                .background(StudyColor.Highlight.resolve()).clickable(role = Role.Button) { onPlay(url) }
                .heightIn(min = 40.dp).padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                V2Asset("7cf67.svg", Modifier.size(20.dp))
                StudyText(stringResource(R.string.dict_play), size = 14, lineHeight = 20,
                    weight = FontWeight.ExtraBold, color = StudyColor.Heading)
            }
        }
        if (front) StudyText(stringResource(R.string.v2_review_02_008), Modifier.fillMaxWidth(),
            size = 13, lineHeight = 18, color = StudyColor.Muted, align = TextAlign.Center)
    }
}
