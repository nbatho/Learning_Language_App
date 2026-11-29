package com.example.languagelearning.core.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.example.languagelearning.core.ui.theme.*

@Composable
fun StudyText(text: String, modifier: Modifier = Modifier, size: Int = 16, lineHeight: Int = 24,
    weight: FontWeight = FontWeight.Normal, color: StudyColor = StudyColor.Text,
    align: TextAlign = TextAlign.Start, maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip) {
    val containsHanzi = text.any { it in '\u3400'..'\u9fff' }
    val textColor = when {
        color == StudyColor.Primary -> StudyColor.Heading
        color == StudyColor.Text && size >= 20 && !containsHanzi -> StudyColor.Heading
        else -> color
    }
    val textWeight = when {
        containsHanzi -> weight
        size >= 20 -> FontWeight.ExtraBold
        weight == FontWeight.SemiBold -> FontWeight.Bold
        else -> weight
    }
    Text(text, modifier, textColor.resolve(), fontSize = size.sp, fontWeight = textWeight,
        fontFamily = if (containsHanzi) NotoSans else Nunito,
        letterSpacing = 0.sp,
        lineHeight = lineHeight.sp, textAlign = align, maxLines = maxLines, overflow = overflow)
}
