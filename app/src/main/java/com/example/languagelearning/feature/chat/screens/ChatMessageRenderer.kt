package com.example.languagelearning.feature.chat.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.languagelearning.core.ui.theme.NotoSans
import com.example.languagelearning.core.ui.theme.Nunito
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.theme.resolve
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

internal sealed interface ChatBlock {
    data class Heading(val level: Int, val text: String) : ChatBlock
    data class Paragraph(val text: String) : ChatBlock
    data class BulletItem(val text: String) : ChatBlock
    data class NumberedItem(val number: String, val text: String) : ChatBlock
    data class Quote(val text: String) : ChatBlock
    data class CodeBlock(val code: String) : ChatBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : ChatBlock
    data object Divider : ChatBlock
}

private val HEADING_REGEX = Regex("^(#{1,3})\\s+(.+)$")
private val BULLET_REGEX = Regex("^\\s*[-*•]\\s+(.+)$")
private val NUMBERED_REGEX = Regex("^\\s*(\\d+)[.)]\\s+(.+)$")
private val QUOTE_REGEX = Regex("^\\s*>\\s?(.*)$")
private val DIVIDER_REGEX = Regex("^\\s*(?:[-*_]\\s*){3,}$")
private val TABLE_SEP_REGEX = Regex("^\\|?(?:\\s*:?-{3,}:?\\s*\\|)+\\s*:?-{3,}:?\\s*\\|?$")

private val INLINE_TOKEN_REGEX = Regex("(`[^`\\n]+`|\\*\\*(?=\\S)(.+?)(?<=\\S)\\*\\*|__(?=\\S)(.+?)(?<=\\S)__|\\*(?=\\S)([^*\\n]+?)(?<=\\S)\\*)")
private val HANZI_RUN_REGEX = Regex("[\\u3400-\\u9FFF\\uF900-\\uFAFF]+")

private val TIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

internal fun formatMessageTime(isoTimestamp: String?): String? {
    if (isoTimestamp.isNullOrBlank()) return null
    return runCatching {
        Instant.parse(isoTimestamp).atZone(ZoneId.systemDefault()).format(TIME_FORMATTER)
    }.getOrNull()
}

private fun parseTableRow(line: String): List<String> =
    line.trim().removePrefix("|").removeSuffix("|").split("|").map { it.trim() }

internal fun parseChatMarkdown(raw: String): List<ChatBlock> {
    val lines = raw.replace("\r\n", "\n").lines()
    val blocks = mutableListOf<ChatBlock>()
    val paragraphBuffer = mutableListOf<String>()

    fun flushParagraph() {
        if (paragraphBuffer.isNotEmpty()) {
            blocks += ChatBlock.Paragraph(paragraphBuffer.joinToString("\n"))
            paragraphBuffer.clear()
        }
    }

    var index = 0
    while (index < lines.size) {
        val line = lines[index]
        val trimmed = line.trim()

        if (trimmed.isEmpty()) {
            flushParagraph()
            index++
            continue
        }

        if (trimmed.startsWith("```")) {
            flushParagraph()
            val codeLines = mutableListOf<String>()
            index++
            while (index < lines.size && !lines[index].trim().startsWith("```")) {
                codeLines += lines[index]
                index++
            }
            if (index < lines.size) index++
            if (codeLines.isNotEmpty()) {
                blocks += ChatBlock.CodeBlock(codeLines.joinToString("\n"))
            }
            continue
        }

        if (trimmed.contains('|') && index + 1 < lines.size && TABLE_SEP_REGEX.matches(lines[index + 1].trim())) {
            flushParagraph()
            val headers = parseTableRow(trimmed)
            index += 2
            val rows = mutableListOf<List<String>>()
            while (index < lines.size && lines[index].trim().contains('|')) {
                val rowLine = lines[index].trim()
                if (rowLine.isEmpty()) break
                rows += parseTableRow(rowLine)
                index++
            }
            if (headers.isNotEmpty()) {
                blocks += ChatBlock.Table(headers, rows)
            }
            continue
        }

        if (DIVIDER_REGEX.matches(trimmed)) {
            flushParagraph()
            blocks += ChatBlock.Divider
            index++
            continue
        }

        HEADING_REGEX.matchEntire(trimmed)?.let { match ->
            flushParagraph()
            blocks += ChatBlock.Heading(match.groupValues[1].length, match.groupValues[2].trim())
            index++
            continue
        }

        QUOTE_REGEX.matchEntire(line)?.let { first ->
            flushParagraph()
            val quoteLines = mutableListOf(first.groupValues[1].trim())
            index++
            while (index < lines.size) {
                val next = QUOTE_REGEX.matchEntire(lines[index]) ?: break
                quoteLines += next.groupValues[1].trim()
                index++
            }
            blocks += ChatBlock.Quote(quoteLines.filter { it.isNotEmpty() }.joinToString("\n"))
            continue
        }

        NUMBERED_REGEX.matchEntire(line)?.let { match ->
            flushParagraph()
            blocks += ChatBlock.NumberedItem(match.groupValues[1], match.groupValues[2].trim())
            index++
            continue
        }

        BULLET_REGEX.matchEntire(line)?.let { match ->
            flushParagraph()
            blocks += ChatBlock.BulletItem(match.groupValues[1].trim())
            index++
            continue
        }

        paragraphBuffer += trimmed
        index++
    }
    flushParagraph()
    return blocks
}

internal fun stripMarkdownForCopy(raw: String): String = raw.trim()

private fun AnnotatedString.Builder.appendWithHanziFont(text: String) {
    var cursor = 0
    for (match in HANZI_RUN_REGEX.findAll(text)) {
        if (match.range.first > cursor) {
            append(text.substring(cursor, match.range.first))
        }
        withStyle(SpanStyle(fontFamily = NotoSans)) {
            append(match.value)
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) {
        append(text.substring(cursor))
    }
}

internal fun buildInlineMarkdown(
    text: String,
    boldColor: Color,
    codeBg: Color,
    codeColor: Color,
): AnnotatedString = buildAnnotatedString {
    var cursor = 0
    for (match in INLINE_TOKEN_REGEX.findAll(text)) {
        if (match.range.first > cursor) {
            appendWithHanziFont(text.substring(cursor, match.range.first))
        }
        val token = match.value
        when {
            token.startsWith("`") && token.endsWith("`") -> {
                val inner = token.substring(1, token.length - 1)
                withStyle(
                    SpanStyle(
                        background = codeBg,
                        color = codeColor,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = if (HANZI_RUN_REGEX.containsMatchIn(inner)) NotoSans else Nunito,
                    ),
                ) {
                    append(" $inner ")
                }
            }
            token.startsWith("**") || token.startsWith("__") -> {
                val inner = token.substring(2, token.length - 2)
                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = boldColor)) {
                    appendWithHanziFont(inner)
                }
            }
            token.startsWith("*") && token.endsWith("*") -> {
                val inner = token.substring(1, token.length - 1)
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                    appendWithHanziFont(inner)
                }
            }
            else -> appendWithHanziFont(token)
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) {
        appendWithHanziFont(text.substring(cursor))
    }
}

@Composable
internal fun ChatMarkdownContent(content: String, modifier: Modifier = Modifier) {
    val blocks = remember(content) { parseChatMarkdown(content) }
    val headingColor = StudyColor.Heading.resolve()
    val textColor = StudyColor.Text.resolve()
    val mutedColor = StudyColor.Muted.resolve()
    val codeBg = StudyColor.Track.resolve()
    val codeColor = StudyColor.BlueInk.resolve()

    SelectionContainer {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            blocks.forEach { block ->
                when (block) {
                    is ChatBlock.Heading -> {
                        val size = if (block.level <= 2) 16.sp else 15.sp
                        Text(
                            text = buildInlineMarkdown(block.text, headingColor, codeBg, codeColor),
                            color = headingColor,
                            fontFamily = Nunito,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = size,
                            lineHeight = 22.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }

                    is ChatBlock.Paragraph -> {
                        Text(
                            text = buildInlineMarkdown(block.text, headingColor, codeBg, codeColor),
                            color = textColor,
                            fontFamily = Nunito,
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                        )
                    }

                    is ChatBlock.BulletItem -> {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                Modifier
                                    .padding(top = 9.dp)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(StudyColor.Primary.resolve()),
                            )
                            Text(
                                text = buildInlineMarkdown(block.text, headingColor, codeBg, codeColor),
                                color = textColor,
                                fontFamily = Nunito,
                                fontSize = 15.sp,
                                lineHeight = 23.sp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    is ChatBlock.NumberedItem -> {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                Modifier
                                    .padding(top = 2.dp)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(StudyColor.BlueTint.resolve()),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = block.number,
                                    color = StudyColor.BlueInk.resolve(),
                                    fontFamily = Nunito,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    lineHeight = 14.sp,
                                )
                            }
                            Text(
                                text = buildInlineMarkdown(block.text, headingColor, codeBg, codeColor),
                                color = textColor,
                                fontFamily = Nunito,
                                fontSize = 15.sp,
                                lineHeight = 23.sp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    is ChatBlock.Quote -> {
                        val shape = RoundedCornerShape(12.dp)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .clip(shape)
                                .background(StudyColor.BlueTint.resolve()),
                        ) {
                            Box(
                                Modifier
                                    .width(4.dp)
                                    .fillMaxHeight()
                                    .background(StudyColor.Blue.resolve()),
                            )
                            Text(
                                text = buildInlineMarkdown(block.text, headingColor, codeBg, codeColor),
                                color = headingColor,
                                fontFamily = Nunito,
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }

                    is ChatBlock.CodeBlock -> {
                        val shape = RoundedCornerShape(12.dp)
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(shape)
                                .background(codeBg)
                                .border(1.dp, StudyColor.Border.resolve(), shape)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = block.code,
                                color = headingColor,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                            )
                        }
                    }

                    is ChatBlock.Table -> {
                        MarkdownTableCard(block, headingColor, textColor, mutedColor, codeBg, codeColor)
                    }

                    ChatBlock.Divider -> {
                        HorizontalDivider(
                            color = StudyColor.Border.resolve(),
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MarkdownTableCard(
    table: ChatBlock.Table,
    headingColor: Color,
    textColor: Color,
    mutedColor: Color,
    codeBg: Color,
    codeColor: Color,
) {
    val shape = RoundedCornerShape(12.dp)
    val borderColor = StudyColor.Border.resolve()
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, borderColor, shape)
            .background(StudyColor.Surface.resolve()),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(StudyColor.Track.resolve())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            table.headers.forEach { header ->
                Text(
                    text = buildInlineMarkdown(header, headingColor, codeBg, codeColor),
                    color = headingColor,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        table.rows.forEach { row ->
            HorizontalDivider(color = borderColor)
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (col in table.headers.indices) {
                    val cell = row.getOrElse(col) { "" }
                    Text(
                        text = buildInlineMarkdown(cell, headingColor, codeBg, codeColor),
                        color = if (cell.isBlank()) mutedColor else textColor,
                        fontFamily = Nunito,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
