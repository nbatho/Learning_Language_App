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
import androidx.compose.ui.Alignment
import com.example.languagelearning.core.ui.v2.V2Asset

/** Full-width touch target, with a wrapping title instead of a clipped trailing icon. */
@Composable
fun StudyNavigationRow(title: String, description: String, onClick: () -> Unit,
    divider: Boolean = true, titleSize: Int = 18) {
    Column(Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                StudyText(title, size = titleSize, lineHeight = 26, weight = FontWeight.Bold, color = StudyColor.Heading)
                if (description.isNotBlank()) StudyText(description, size = 13, lineHeight = 19, color = StudyColor.Muted)
            }
            V2Asset("0e1b8.svg", Modifier.size(24.dp))
        }
        if (divider) HorizontalDivider(color = StudyColor.Border.resolve())
    }
}
