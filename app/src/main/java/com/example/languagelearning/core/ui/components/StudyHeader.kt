package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.theme.StudyColor

@Composable
fun StudyHeader(context: String, title: String, subtitle: String, boldSubtitle: Boolean = false) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        StudyText(context, size = 12, lineHeight = 17, weight = FontWeight.Medium, color = StudyColor.Heading)
        StudyText(title, size = 28, lineHeight = 40, weight = FontWeight.ExtraBold)
        StudyText(subtitle, size = 15, lineHeight = 21, color = StudyColor.Muted,
            weight = if (boldSubtitle) FontWeight.Bold else FontWeight.Normal)
    }
}
