package com.example.languagelearning.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.languagelearning.core.ui.theme.*

@Composable
fun StudyProgress(progress: Float) {
    val ratio = progress.coerceIn(0f, 1f)
    Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(999.dp))
        .background(StudyColor.Track.resolve()).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(ratio, 0f..1f)
        }) {
        if (ratio > 0f) Box(Modifier.fillMaxWidth(ratio).fillMaxHeight()
            .background(StudyColor.Primary.resolve(), RoundedCornerShape(999.dp)))
    }
}
