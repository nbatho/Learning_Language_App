package com.example.languagelearning.core.ui.v2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.theme.*

@Composable
fun V2IconBadge(asset: String, tone: StudyColor = StudyColor.Highlight) {
    Box(Modifier.size(44.dp).background(tone.resolve(), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
        V2Asset(asset, Modifier.size(24.dp))
    }
}

@Composable
fun V2ActionRow(title: String, description: String, asset: String, onClick: () -> Unit,
    plain: Boolean = false, tone: StudyColor = StudyColor.Highlight, danger: Boolean = false,
    insetBorder: Boolean = false) {
    val content: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth().heightIn(min = 44.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            V2IconBadge(asset, tone)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                StudyText(title, size = 16, lineHeight = 22, weight = FontWeight.ExtraBold, color = if (danger) StudyColor.Error else StudyColor.Heading)
                if (description.isNotBlank()) StudyText(description, size = 13, lineHeight = 18, color = StudyColor.Muted)
            }
            if (!danger) V2Asset("0e1b8.svg", Modifier.size(24.dp))
        }
    }
    if (plain) Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClick = onClick).padding(vertical = 10.dp)) { content() }
    else StudyPanel(color = StudyColor.Surface, border = StudyColor.Border, radius = 16,
        horizontalPadding = if (insetBorder) 16 else 14, verticalPadding = if (insetBorder) 14 else 12,
        onClick = onClick) { content() }
}

@Composable
fun V2StatTile(value: String, label: String, asset: String, modifier: Modifier = Modifier) {
    StudyPanel(modifier, color = StudyColor.Surface, border = StudyColor.Border, radius = 16, horizontalPadding = 12, verticalPadding = 12) {
        Row(Modifier.fillMaxWidth().heightIn(min = 44.dp), horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically) {
            V2Asset(asset, Modifier.size(24.dp))
            Column(Modifier.weight(1f)) {
                StudyText(value, size = 20, lineHeight = 26, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
                if (label.isNotBlank())
                    StudyText(label, size = 12, lineHeight = 16, weight = FontWeight.Bold, color = StudyColor.Muted)
            }
        }
    }
}

@Composable
fun V2BackButton(onBack: () -> Unit, enabled: Boolean = true) {
    val backLabel = stringResource(R.string.v2_action_back)
    StudyPanel(Modifier.size(48.dp).semantics { contentDescription = backLabel }, color = StudyColor.Surface, border = StudyColor.Border, radius = 12,
        horizontalPadding = 8, verticalPadding = 8, onClick = if (enabled) onBack else null) { V2Asset("4459f.svg", Modifier.size(24.dp)) }
}

@Composable
fun V2TopBar(context: String, title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        V2BackButton(onBack)
        Column(Modifier.weight(1f)) {
            StudyText(context, size = 12, lineHeight = 16, weight = FontWeight.Bold, color = StudyColor.Muted)
            StudyText(title, size = 16, lineHeight = 22, weight = FontWeight.ExtraBold, color = StudyColor.Heading)
        }
        trailing?.invoke()
    }
}
