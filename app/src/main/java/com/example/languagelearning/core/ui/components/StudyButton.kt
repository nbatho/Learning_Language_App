package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.theme.*

@Composable
fun StudyButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier,
    background: StudyColor = StudyColor.Primary, foreground: StudyColor = StudyColor.OnPrimary,
    border: StudyColor? = null, align: TextAlign = TextAlign.Center, enabled: Boolean = true) {
    Button(onClick = onClick, modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        enabled = enabled, shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = background.resolve(), contentColor = foreground.resolve()),
        border = border?.let { BorderStroke(1.dp, it.resolve()) }, contentPadding = PaddingValues(16.dp)) {
        Text(label, Modifier.fillMaxWidth(), style = MaterialTheme.typography.labelLarge, textAlign = align)
    }
}
