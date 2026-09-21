package com.example.languagelearning.feature.progress.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.theme.*

/** Zero baseline, with the same values presented as text in the accessible data table. */
@Composable
fun WeeklyChart(days: List<String>, minutes: List<Int>) {
    val maximum = (minutes.maxOrNull() ?: 1).coerceAtLeast(1)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        days.zip(minutes).forEach { (day, value) ->
            Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = "$day: $value phút" },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StudyText(value.toString(), size = 12, lineHeight = 16, align = TextAlign.Center)
                Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.BottomCenter) {
                    Box(Modifier.fillMaxWidth().fillMaxHeight(value.toFloat() / maximum)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)).background(StudyColor.Primary.resolve()))
                }
                StudyText(day, size = 12, lineHeight = 16, align = TextAlign.Center)
            }
        }
    }
}
