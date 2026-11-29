package com.example.languagelearning.feature.progress.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.theme.*

/** Bars share a zero baseline. Values and date labels are included in each accessible chart column. */
@Composable
fun WeeklyChart(days: List<String>, minutes: List<Int>) {
    val maximum = minutes.maxOrNull()?.coerceAtLeast(1) ?: 1
    val highlight = minutes.indexOf(maximum)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        days.zip(minutes).forEachIndexed { index, (day, value) ->
            Column(Modifier.weight(1f).clearAndSetSemantics { contentDescription = "$day: $value phút" },
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(118.dp), contentAlignment = Alignment.BottomCenter) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        StudyText(value.toString(), size = 11, lineHeight = 15, weight = FontWeight.Bold)
                        if (value > 0) Box(Modifier.width(22.dp).height((100f * value / maximum).dp)
                            .background((if (index == highlight) StudyColor.Primary else StudyColor.Outline).resolve(),
                                RoundedCornerShape(6.dp)))
                    }
                }
                StudyText(day, Modifier.padding(top = 3.dp), size = 11, lineHeight = 16, color = StudyColor.Muted)
            }
        }
    }
}
