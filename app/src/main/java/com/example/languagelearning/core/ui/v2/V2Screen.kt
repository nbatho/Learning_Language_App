package com.example.languagelearning.core.ui.v2

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.v2.generated.v2Layouts
import com.example.languagelearning.R
import kotlin.math.roundToInt

private val LocalBindings = staticCompositionLocalOf { V2Bindings() }
private val LocalActions = staticCompositionLocalOf { ScreenActions.Preview }
private val LocalChoices = staticCompositionLocalOf<MutableMap<String, String>> { mutableMapOf() }
private val LocalMultiGroups = staticCompositionLocalOf<Set<String>> { emptySet() }

fun hasV2Layout(route: String): Boolean = route in v2Layouts
val v2Routes: Set<String> get() = v2Layouts.keys

/** Reuse an original native component inside an interactive feature slot. */
@Composable
internal fun V2Part(route: String, name: String, modifier: Modifier = Modifier, bindings: V2Bindings = V2Bindings(),
    actions: ScreenActions = ScreenActions.Preview) {
    val root = remember(route) { requireNotNull(v2Layouts[route]).invoke() }
    fun find(n: V2Layout): V2Layout? = if (n.name == name || n.id == name) n else n.children.firstNotNullOfOrNull(::find)
    val part = find(root) ?: return
    CompositionLocalProvider(LocalBindings provides bindings, LocalActions provides actions) { V2Element(part, modifier) }
}

@Composable
fun V2Screen(route: String, actions: ScreenActions = ScreenActions.Preview, bindings: V2Bindings = V2Bindings()) {
    val screen = remember(route) { requireNotNull(v2Layouts[route]) { "Missing V2 handoff: $route" }.invoke() }
    val content = screen.children.first { it.name.startsWith("Content") }
    val footer = screen.children.firstOrNull { it.name == "Primary action" || it.name == "Composer" }
    val choices = remember(route) { mutableStateMapOf<String, String>() }
    val multiGroups = remember(route) {
        fun find(n: V2Layout): List<String> = (if (route == "PLAN-03" && n.name == "Chips") listOf(n.id) else emptyList()) + n.children.flatMap(::find)
        find(screen).toSet()
    }
    CompositionLocalProvider(LocalBindings provides bindings, LocalActions provides actions, LocalChoices provides choices, LocalMultiGroups provides multiGroups) {
        StudyScreen(gap = content.gap.roundToInt(), topPadding = content.padding[1].roundToInt(),
            horizontalPadding = content.padding[0].roundToInt(), footerHorizontalPadding = if (footer?.name == "Composer") 0 else footer?.padding?.get(0)?.roundToInt() ?: 24,
            footerVerticalPadding = if (footer?.name == "Composer") 0 else 12,
            centerContent = content.main == "CENTER",
            footer = if (footer == null) null else ({
                if (footer.name == "Composer") V2Element(footer, Modifier.fillMaxWidth())
                else bindings.slots["Primary action"]?.invoke() ?: Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(footer.gap.dp)) {
                    footer.children.forEach { V2Element(it, Modifier.fillMaxWidth(), footer.id) }
                }
            })) {
            if (screen.needsBackButton(route)) V2BackButton(bindings.handlers["Back"] ?: actions.back, enabled = !bindings.busy)
            if (bindings.error != null || bindings.message != null) OperationStatus(bindings.error, bindings.message)
            content.children.filterNot { it.id in bindings.hidden || it.name in bindings.hidden }
                .forEach { V2Element(it, childModifier(it, content), content.id) }
        }
    }
}

@Composable
private fun childModifier(n: V2Layout, parent: V2Layout): Modifier = when {
    n.horizontal == "FILL" -> Modifier.fillMaxWidth()
    n.horizontal == "FIXED" && n.kind != "text" ->
        Modifier.width(if (n.action.isNotEmpty() && !LocalBindings.current.preserveGeometry) n.width.coerceAtLeast(48f).dp else n.width.dp)
    else -> Modifier
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun V2Element(n: V2Layout, modifier: Modifier = Modifier, parent: String = "") {
    val bindings = LocalBindings.current
    val slot = bindings.slots[n.id] ?: bindings.slots[n.name]
    if (slot != null) { Box(modifier) { slot() }; return }
    if (n.name == "Demo link") return
    val actions = LocalActions.current
    val choices = LocalChoices.current
    val text = if (n.text == 0) "" else stringResource(n.text)
    val handler = bindings.handlers[n.id] ?: bindings.handlers[n.name]
    val choice = n.name == "V2/Chip" || n.name.startsWith("Answer /") || n.name.startsWith("Mode /") || n.name.startsWith("Option /")
    val multiple = parent in LocalMultiGroups.current
    val controlled = bindings.selected[n.id] ?: bindings.selected[n.name]
    val selected = controlled ?: (if (multiple) choices[n.id]?.toBooleanStrictOrNull() else choices[parent]?.let { it == n.id }) ?: (choice && n.fill in listOf(StudyColor.Highlight, StudyColor.BlueTint))
    val clickable = handler != null || n.action.isNotEmpty() || choice
    val shape = if (n.corners.size == 4) RoundedCornerShape(n.corners[0].dp, n.corners[1].dp, n.corners[2].dp, n.corners[3].dp) else RoundedCornerShape(n.radius.dp)
    var m = modifier.alpha(n.opacity)
    if (clickable && !bindings.preserveGeometry) m = m.sizeIn(minWidth = 48.dp, minHeight = 48.dp)
    if (n.vertical == "FIXED" && n.kind != "text") m = m.heightIn(min = n.height.dp)
    // A fill-height card inside the scroll region retains its intended reading/touch area.
    if (n.vertical == "FILL" && (n.name.startsWith("Flashcard") || n.name == "V2/Flashcard")) m = m.heightIn(min = n.height.dp)
    val designChip = bindings.preserveGeometry && n.name == "V2/Chip"
    val fill = if (designChip) {
        if (selected) StudyColor.Highlight else StudyColor.Surface
    } else if (choice && (controlled != null || choices.containsKey(if (multiple) n.id else parent))) {
        if (selected) StudyColor.BlueTint else StudyColor.Surface
    } else n.fill
    val stroke = when {
        designChip -> if (selected) StudyColor.PrimaryEdge else StudyColor.Border
        choice && (controlled != null || choices.containsKey(if (multiple) n.id else parent)) ->
            if (selected) StudyColor.BlueInk else StudyColor.InputBorder
        clickable && !bindings.preserveGeometry && n.stroke in setOf(StudyColor.Outline, StudyColor.Border) -> StudyColor.InputBorder
        else -> n.stroke
    }
    if (n.radius > 0f || n.corners.isNotEmpty()) m = m.clip(shape)
    val bottomEdge = (n.border[3] - n.border[0]).coerceAtLeast(0f)
    if (stroke != StudyColor.Transparent && bottomEdge > 0f) m = m.background(stroke.resolve(), shape).padding(bottom = bottomEdge.dp)
    if (fill != StudyColor.Transparent && n.kind != "text") m = m.background(fill.resolve(), shape)
    if (stroke != StudyColor.Transparent) {
        val edgeColor = stroke.resolve()
        m = if (n.border[0] == 0f && n.border[1] > 0f && n.border[2] == 0f && n.border[3] == 0f) m.drawBehind {
            val width = n.border[1].dp.toPx()
            drawLine(edgeColor, Offset(0f, width / 2), Offset(size.width, width / 2), width)
        } else m.border(n.border[0].coerceAtLeast(1f).dp, edgeColor, shape)
    }
    if (clickable) {
        val description = when (n.name) {
            "Back" -> stringResource(R.string.v2_action_back)
            "Voice" -> stringResource(R.string.v2_action_voice)
            "Send" -> stringResource(R.string.v2_send_message)
            else -> null
        }
        if (description != null) m = m.semantics { contentDescription = description }
        if (choice) m = m.semantics { this.selected = selected }
        m = m.clickable(enabled = !bindings.busy, role = if (multiple) Role.Checkbox else if (choice) Role.RadioButton else Role.Button) {
            if (choice) { if (multiple) choices[n.id] = (!selected).toString() else choices[parent] = n.id }
            when {
                handler != null -> handler()
                n.action == "back" -> actions.back()
                n.action.startsWith("operation:") -> actions.perform(n.action.removePrefix("operation:"))
                n.action.isNotEmpty() -> actions.navigate(n.action)
            }
        }
    }
    when {
        n.name == "Input" && parent.isNotEmpty() -> {
            var draft by rememberSaveable(n.id) { mutableStateOf("") }
            val input = bindings.fields[n.id]
            val messageLabel = stringResource(R.string.v2_message)
            val hint = n.children.firstOrNull()?.text?.let { stringResource(it) }.orEmpty()
            BasicTextField(input?.value ?: draft, { input?.change?.invoke(it) ?: run { draft = it } },
                m.innerPadding(n).semantics { contentDescription = messageLabel },
                enabled = !bindings.busy, textStyle = TextStyle(fontFamily = Nunito, fontSize = 15.sp, color = StudyColor.Heading.resolve()),
                decorationBox = { inner -> Box { if ((input?.value ?: draft).isEmpty()) StudyText(hint, size = 15, lineHeight = 21, color = StudyColor.Muted); inner() } })
        }
        n.name == "V2/Field" -> {
            val label = n.children.firstOrNull { it.kind == "text" }?.text?.let { stringResource(it) }.orEmpty()
            val box = n.children.firstOrNull { it.name == "Box" }
            val input = bindings.fields[n.id]
            val placeholder = if (input == null) {
                box?.children?.firstOrNull()?.text?.let { stringResource(it) }.orEmpty()
            } else if (input.keyboardType == KeyboardType.Email) {
                stringResource(R.string.auth_email_input_hint)
            } else ""
            val help = n.children.lastOrNull()?.takeIf { it.kind == "text" && it != n.children.firstOrNull() }?.text?.let { stringResource(it) }.orEmpty()
            var draft by rememberSaveable(n.id) { mutableStateOf("") }
            StudyField(label, placeholder, help, input?.value ?: draft, { value ->
                if (input != null) input.change(value) else draft = value
            },
                modifier = modifier, password = input?.password == true, keyboardType = input?.keyboardType,
                error = input?.error, enabled = !bindings.busy,
                fieldBorder = box?.stroke?.takeUnless { it == StudyColor.Transparent },
                imeAction = input?.imeAction ?: ImeAction.Done, onImeAction = input?.submit, autofill = input?.autofill)
        }
        n.name == "V2/OTP" -> {
            var draft by rememberSaveable(n.id) { mutableStateOf("") }
            val input = bindings.fields[n.id]
            val codeLabel = stringResource(R.string.auth_verification_code)
            val value = input?.value ?: draft
            BasicTextField(value, { raw ->
                val digits = raw.filter(Char::isDigit).take(6)
                input?.change?.invoke(digits) ?: run { draft = digits }
            }, modifier.fillMaxWidth().semantics {
                contentDescription = codeLabel
                input?.error?.let { error(it) }
            }, singleLine = true,
                enabled = !bindings.busy, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(onDone = { if (!bindings.busy) input?.submit?.invoke() }),
                textStyle = TextStyle(color = StudyColor.Heading.resolve(), fontFamily = Nunito),
                decorationBox = { inner ->
                    Box {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(6) { index ->
                                Box(Modifier.weight(1f).height(54.dp).border(2.dp,
                                    (if (input?.error != null) StudyColor.Error else if (index == value.length) StudyColor.PrimaryEdge else StudyColor.Border).resolve(),
                                    RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                                    StudyText(value.getOrNull(index)?.toString() ?: "", size = 22, lineHeight = 30, weight = FontWeight.ExtraBold)
                                }
                            }
                        }
                        // Keep the actual editable field in the semantics tree and keyboard focus path.
                        Box(Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(12.dp))) { androidx.compose.foundation.layout.Box(Modifier.size(1.dp)) { inner() } }
                    }
                })
            input?.error?.let { StudyText(it, size = 13, lineHeight = 18, color = StudyColor.Error) }
        }
        n.name == "Form/Search" -> {
            var query by rememberSaveable(n.id) { mutableStateOf("") }
            val hint = n.children.firstOrNull { it.kind == "text" }?.text?.let { stringResource(it) }.orEmpty()
            Row(m.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                n.children.firstOrNull { it.asset.isNotEmpty() }?.let { V2Asset(it.asset, Modifier.size(24.dp)) }
                BasicTextField(query, { query = it }, Modifier.weight(1f).semantics { contentDescription = hint },
                    singleLine = true, textStyle = TextStyle(fontFamily = Nunito, fontSize = 15.sp, color = StudyColor.Heading.resolve()),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = {
                        actions.navigate(if (routeLanguageHint(hint)) "LOOKUP-12" else "LOOKUP-02")
                    }), decorationBox = { inner -> Box { if (query.isEmpty()) StudyText(hint, size = 15, lineHeight = 21, color = StudyColor.Muted); inner() } })
                n.children.lastOrNull { it.kind != "text" && it.name == "Voice" }?.let { V2Element(it) }
            }
        }
        n.kind == "text" -> {
            val value = bindings.texts[n.id] ?: bindings.texts[n.name] ?: bindings.texts[text] ?: text
            val ink = if (n.fill == StudyColor.Blue) StudyColor.BlueInk else n.fill
            val fixedGlyph = n.hanzi && n.size >= 96f
            val fontSize = if (fixedGlyph) with(LocalDensity.current) { n.size.dp.toSp() } else n.size.sp
            val lineHeight = if (fixedGlyph) with(LocalDensity.current) { n.line.dp.toSp() } else n.line.sp
            val textModifier = if (bindings.preserveGeometry && n.hanzi && n.size == 40f && n.height == 52f &&
                LocalDensity.current.fontScale <= 1f) {
                m.height(n.height.dp).wrapContentHeight(unbounded = true)
            } else m
            Text(value, textModifier, color = ink.resolve(), fontFamily = if (n.hanzi) NotoSans else Nunito,
                fontWeight = FontWeight(n.weight), fontSize = fontSize, lineHeight = lineHeight,
                letterSpacing = 0.sp, textAlign = when (n.align) { "CENTER" -> TextAlign.Center; "RIGHT" -> TextAlign.End; else -> TextAlign.Start })
        }
        n.asset.isNotEmpty() -> V2Asset(n.asset, m.size(n.width.dp, n.height.dp))
        n.name == "V2/ProgressBar" -> {
            val ratio = if (n.width > 0f) (n.children.firstOrNull()?.width ?: 0f) / n.width else 0f
            StudyProgress(ratio)
        }
        n.kind == "row" && (n.wrap || n.name == "Topics" || n.name == "Rules" || n.name == "Pad tools" || n.children.zipWithNext().any { (a, b) -> b.x < a.x && b.y > a.y + 1f }) -> {
            val columns = n.children.takeWhile { it.y == n.children.first().y }.size
            val grid = columns > 1 && n.children.all { it.horizontal == "FIXED" && it.width == n.children.first().width }
            val rowGap = if (bindings.preserveGeometry && n.name == "Characters") n.gap.dp else 8.dp
            if (grid) Column(m.innerPadding(n), verticalArrangement = Arrangement.spacedBy(rowGap)) {
                n.children.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(n.gap.dp)) {
                        row.forEach { V2Element(it, Modifier.weight(1f), n.id) }
                        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            } else FlowRow(m.innerPadding(n), horizontalArrangement = Arrangement.spacedBy(n.gap.dp, if (n.main == "CENTER") Alignment.CenterHorizontally else Alignment.Start), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                n.children.forEach { V2Element(it, childModifier(it, n), n.id) }
            }
        }
        n.kind == "row" -> Row(m.innerPadding(n), horizontalArrangement = when (n.main) {
            "CENTER" -> Arrangement.spacedBy(n.gap.dp, Alignment.CenterHorizontally)
            "MAX" -> Arrangement.spacedBy(n.gap.dp, Alignment.End)
            "SPACE_BETWEEN" -> Arrangement.SpaceBetween
            else -> Arrangement.spacedBy(n.gap.dp)
        }, verticalAlignment = when (n.cross) { "CENTER" -> Alignment.CenterVertically; "MAX" -> Alignment.Bottom; else -> Alignment.Top }) {
            n.children.forEach { child ->
                val cm = if (child.horizontal == "FILL") Modifier.weight(child.width.coerceAtLeast(1f)) else childModifier(child, n)
                V2Element(child, cm, n.id)
            }
        }
        n.kind == "column" -> Column(m.innerPadding(n), verticalArrangement = when (n.main) {
            "CENTER" -> Arrangement.spacedBy(n.gap.dp, Alignment.CenterVertically)
            "MAX" -> Arrangement.spacedBy(n.gap.dp, Alignment.Bottom)
            "SPACE_BETWEEN" -> Arrangement.SpaceBetween
            else -> Arrangement.spacedBy(n.gap.dp)
        }, horizontalAlignment = when (n.cross) { "CENTER" -> Alignment.CenterHorizontally; "MAX" -> Alignment.End; else -> Alignment.Start }) {
            n.children.forEach { V2Element(it, childModifier(it, n), n.id) }
        }
        n.children.isNotEmpty() -> {
            // Free-positioned decorative waveforms/plots retain relative geometry inside a scalable box.
            Layout({ n.children.forEach { V2Element(it, Modifier, n.id) } }, m) { measurables, constraints ->
                val width = if (constraints.hasBoundedWidth) constraints.maxWidth.coerceAtMost(n.width.dp.roundToPx()) else n.width.dp.roundToPx()
                val scale = if (n.width > 0f) width / n.width else 1f
                val placeables = measurables.mapIndexed { index, measurable ->
                    val child = n.children[index]
                    measurable.measure(Constraints.fixed((child.width * scale).roundToInt().coerceAtLeast(0), (child.height * scale).roundToInt().coerceAtLeast(0)))
                }
                layout(width, constraints.constrainHeight((n.height * scale).roundToInt())) {
                    placeables.forEachIndexed { index, p -> p.placeRelative((n.children[index].x * scale).roundToInt(), (n.children[index].y * scale).roundToInt()) }
                }
            }
        }
        else -> Spacer(m.sizeIn(minWidth = n.width.dp, minHeight = n.height.dp))
    }
}

private fun routeLanguageHint(hint: String) = hint.contains("English", true) || hint.contains("tiếng Anh", true)
private fun Modifier.innerPadding(n: V2Layout): Modifier = padding(
    start = (n.padding[0] + n.border[0]).dp, top = (n.padding[1] + n.border[1]).dp,
    end = (n.padding[2] + n.border[2]).dp, bottom = (n.padding[3] + n.border[3] - (n.border[3] - n.border[0]).coerceAtLeast(0f)).dp)
