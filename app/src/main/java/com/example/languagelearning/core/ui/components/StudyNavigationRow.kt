package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.theme.*

/** Full-width touch target, with a wrapping title instead of a clipped trailing icon. */
@Composable
fun StudyNavigationRow(title: String, description: String, onClick: () -> Unit,
    divider: Boolean = true, titleSize: Int = 18) {
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)) {
        Column(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            StudyText(title, size = titleSize, lineHeight = 26, weight = FontWeight.Bold, color = StudyColor.Heading)
            StudyText(description, size = 13, lineHeight = 19, color = StudyColor.Muted)
        }
        if (divider) HorizontalDivider(color = StudyColor.Border.resolve())
    }
}
