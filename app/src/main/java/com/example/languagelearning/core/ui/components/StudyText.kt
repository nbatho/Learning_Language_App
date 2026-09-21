package com.example.languagelearning.core.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.languagelearning.core.ui.theme.*

@Composable
fun StudyText(text: String, modifier: Modifier = Modifier, size: Int = 16, lineHeight: Int = 24,
    weight: FontWeight = FontWeight.Normal, color: StudyColor = StudyColor.Text,
    align: TextAlign = TextAlign.Start) {
    Text(text, modifier, color.resolve(), fontSize = size.sp, fontWeight = weight,
        fontFamily = NotoSans, lineHeight = lineHeight.sp, textAlign = align)
}
