package com.example.languagelearning.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.*
import com.example.languagelearning.core.ui.theme.StudyColor

@Composable
fun OperationStatus(error: String?, message: String?) {
    val text = error ?: message ?: return
    StudyText(text, color = if (error != null) StudyColor.Error else StudyColor.Primary,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
}
