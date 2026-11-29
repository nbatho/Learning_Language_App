package com.example.languagelearning.feature.hanzi.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.StudyPanel
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.theme.StudyColor

@Composable
internal fun StrokeCheckFeedback(matches: List<StrokeMatch?>, totalStrokes: Int) {
    val complete = matches.size == totalStrokes && matches.withIndex().all { (index, match) -> match.isCorrectAt(index) }
    StudyPanel(
        color = if (complete) StudyColor.Highlight else StudyColor.BlueTint,
        border = if (complete) StudyColor.Primary else StudyColor.Blue,
        gap = 6,
    ) {
        StudyText(stringResource(R.string.hanzi_check_result), weight = FontWeight.ExtraBold)
        if (complete) {
            StudyText(stringResource(R.string.hanzi_check_correct), color = StudyColor.SuccessInk)
        } else {
            if (matches.size < totalStrokes) {
                StudyText(stringResource(R.string.hanzi_check_missing, totalStrokes - matches.size))
            }
            matches.forEachIndexed { index, match ->
                val number = index + 1
                val message = when {
                    index >= totalStrokes -> stringResource(R.string.hanzi_check_extra, number)
                    match == null -> stringResource(R.string.hanzi_check_unmatched, number)
                    match.referenceIndex != index && match.reversed ->
                        stringResource(R.string.hanzi_check_order_and_direction, number, match.referenceIndex + 1)
                    match.referenceIndex != index ->
                        stringResource(R.string.hanzi_check_order, number, match.referenceIndex + 1)
                    match.reversed -> stringResource(R.string.hanzi_check_direction, number)
                    else -> null
                }
                message?.let { StudyText(it, size = 14, lineHeight = 20, color = StudyColor.Error) }
            }
        }
    }
}
